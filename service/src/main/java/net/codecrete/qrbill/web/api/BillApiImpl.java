//
// Swiss QR Bill Generator
// Copyright (c) 2020 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.codecrete.qrbill.generator.*;
import net.codecrete.qrbill.web.model.QrBill;
import net.codecrete.qrbill.web.model.QrCodeInformation;
import net.codecrete.qrbill.web.model.ValidationMessage;
import net.codecrete.qrbill.web.model.ValidationResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@ApplicationScoped
public class BillApiImpl implements BillApi {

    private final MessageLocalizer messageLocalizer;

    private final HttpHeaders httpHeaders;

    public BillApiImpl(MessageLocalizer messageLocalizer, HttpHeaders httpHeaders) {
        this.messageLocalizer = messageLocalizer;
        this.httpHeaders = httpHeaders;
    }

    @Override
    public ValidationResponse decodeQRCode(QrCodeInformation qrCodeInformation) {
        ValidationResult result;
        try {
            Bill bill = QRBill.decodeQrCodeText(qrCodeInformation.getText());
            bill.setCharacterSet(SPSCharacterSet.EXTENDED_LATIN);
            result = QRBill.validate(bill);
        } catch (QRBillValidationError e) {
            result = e.getValidationResult();
        }
        return createValidationResponse(result);
    }

    @Override
    public Response generateBill(QrBill qrBill) {
        Bill bill = DtoConverter.fromDtoQrBill(qrBill);
        setFormatDefaults(bill);
        return generateImage(bill);
    }

    @Override
    public Response getBillImage(String billID, String outputSize, String graphicsFormat) {
        Bill bill = BillId.decode(billID);
        if (bill == null)
            return badRequest("Invalid bill ID. Validate bill data to get a valid ID");

        setFormatDefaults(bill);
        if (outputSize != null) {
            OutputSize size = getOutputSize(outputSize);
            if (size == null)
                return badRequest("Invalid value for outputSize: " + outputSize);
            bill.getFormat().setOutputSize(size);
        }
        if (graphicsFormat != null) {
            GraphicsFormat format = getGraphicsFormat(graphicsFormat);
            if (format == null)
                return badRequest("Invalid value for graphicsFormat: " + graphicsFormat);
            bill.getFormat().setGraphicsFormat(format);
        }
        return generateImage(bill);
    }

    private static Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.TEXT_PLAIN)
                .entity(message)
                .build();
    }

    private Response generateImage(Bill bill) {
        updateForAdviceOnly(bill);

        byte[] result = QRBill.generate(bill);
        MediaType contentType = getContentType(bill.getFormat().getGraphicsFormat());
        return Response.ok(result, contentType).build();
    }

    @Override
    public ValidationResponse validateBill(QrBill qrBill) {
        ValidationResult result = QRBill.validate(DtoConverter.fromDtoQrBill(qrBill));
        return createValidationResponse(result);
    }

    private void updateForAdviceOnly(Bill bill) {
        if (bill.getAmount() == null || BigDecimal.ZERO.compareTo(bill.getAmount()) != 0)
            return;

        bill.setUnstructuredMessage(
                MultilingualText.getText(MultilingualText.KEY_DO_NOT_USE_FOR_PAYMENT, bill.getFormat().getLanguage()));
    }

    private ValidationResponse createValidationResponse(ValidationResult result) {
        // Get validated data
        Bill validatedBill = result.getCleanedBill();

        ValidationResponse response = new ValidationResponse();
        response.setValid(result.isValid());

        // Generate localized messages (omitted if there are none)
        if (result.hasMessages()) {
            List<ValidationMessage> messages
                    = DtoConverter.toDtoValidationMessageList(result.getValidationMessages());
            messageLocalizer.translateMessages(messages, httpHeaders);
            response.setValidationMessages(messages);
        }
        response.setValidatedBill(DtoConverter.toDtoQrBill(validatedBill));

        // generate QR code text and bill ID
        if (!result.hasErrors()) {
            String qrCodeText = QRBill.encodeQrCodeText(validatedBill);
            response.setQrCodeText(qrCodeText);
            response.setBillID(BillId.generate(qrCodeText, DtoConverter.toDtoBillFormat(validatedBill.getFormat())));
        }

        return response;
    }

    /**
     * Sets the format defaults of the service (which differ from the library's).
     * <p>
     * The values are taken from the bill's format, the request headers or the
     * service defaults (in that order). The values are read before a missing format
     * is created as a new format is pre-filled with the library defaults.
     * </p>
     */
    private void setFormatDefaults(Bill bill) {
        BillFormat format = bill.getFormat();
        OutputSize outputSize = null;
        Language language = null;
        SeparatorType separatorType = null;
        GraphicsFormat graphicsFormat = null;
        String fontFamily = null;

        if (format != null) {
            outputSize = format.getOutputSize();
            language = format.getLanguage();
            separatorType = format.getSeparatorType();
            graphicsFormat = format.getGraphicsFormat();
            fontFamily = format.getFontFamily();
        } else {
            format = new BillFormat();
            bill.setFormat(format);
        }

        if (language == null)
            language = languageFromRequestHeader();
        if (graphicsFormat == null)
            graphicsFormat = Objects.requireNonNullElse(graphicsFormatFromRequestHeader(), GraphicsFormat.SVG);

        format.setOutputSize(Objects.requireNonNullElse(outputSize, OutputSize.A4_PORTRAIT_SHEET));
        format.setLanguage(language);
        format.setSeparatorType(Objects.requireNonNullElse(separatorType, SeparatorType.SOLID_LINE_WITH_SCISSORS));
        format.setFontFamily(Objects.requireNonNullElse(fontFamily, "Helvetica,Arial,\"Liberation Sans\""));
        format.setGraphicsFormat(graphicsFormat);
    }

    private static OutputSize getOutputSize(String value) {
        return switch (value) {
            case "a4-portrait-sheet" -> OutputSize.A4_PORTRAIT_SHEET;
            case "qr-bill-only" -> OutputSize.QR_BILL_ONLY;
            case "qr-bill-with-horizontal-line" -> OutputSize.QR_BILL_EXTRA_SPACE;
            case "qr-code-only" -> OutputSize.QR_CODE_ONLY;
            case "payment-part-only" -> OutputSize.PAYMENT_PART_ONLY;
            default -> null;
        };
    }

    private static GraphicsFormat getGraphicsFormat(String value) {
        return switch (value) {
            case "svg" -> GraphicsFormat.SVG;
            case "pdf" -> GraphicsFormat.PDF;
            case "png" -> GraphicsFormat.PNG;
            default -> null;
        };
    }

    private static final MediaType MEDIA_TYPE_APPLICATION_PDF = new MediaType("application", "pdf");
    private static final MediaType MEDIA_TYPE_IMAGE_SVG = new MediaType("image", "svg+xml");
    private static final MediaType MEDIA_TYPE_IMAGE_PNG = new MediaType("image", "png");

    private GraphicsFormat graphicsFormatFromRequestHeader() {
        for (MediaType mediaType : httpHeaders.getAcceptableMediaTypes()) {
            if (mediaType.isCompatible(MEDIA_TYPE_IMAGE_SVG))
                return GraphicsFormat.SVG;
            if (mediaType.isCompatible(MEDIA_TYPE_APPLICATION_PDF))
                return GraphicsFormat.PDF;
            if (mediaType.isCompatible(MEDIA_TYPE_IMAGE_PNG))
                return GraphicsFormat.PNG;
        }

        return null;
    }

    private static MediaType getContentType(GraphicsFormat graphicsFormat) {
        return switch(graphicsFormat) {
            case SVG -> MEDIA_TYPE_IMAGE_SVG;
            case PDF -> MEDIA_TYPE_APPLICATION_PDF;
            case PNG -> MEDIA_TYPE_IMAGE_PNG;
        };
    }

    private static final Set<String> BILL_LANGUAGES = Set.of("de", "fr", "it", "en", "rm");

    private Language languageFromRequestHeader() {
        return Language.valueOf(AcceptLanguage.select(httpHeaders, BILL_LANGUAGES).toUpperCase(Locale.ROOT));
    }

    @SuppressWarnings("unused")
    @ServerExceptionMapper
    public Response mapException(QRBillValidationError ex) {
        List<ValidationMessage> messages
                = DtoConverter.toDtoValidationMessageList(ex.getValidationResult().getValidationMessages());
        messageLocalizer.translateMessages(messages, httpHeaders);
        return Response
            .status(422, "Unprocessable Entity")
            .entity(messages)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }
}
