//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.web.api;

import net.codecrete.qrbill.generator.*;
import net.codecrete.qrbill.web.model.Address;
import net.codecrete.qrbill.web.model.AlternativeScheme;
import net.codecrete.qrbill.web.model.BillFormat;
import net.codecrete.qrbill.web.model.CharacterSet;
import net.codecrete.qrbill.web.model.QrBill;
import net.codecrete.qrbill.web.model.ValidationMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class DtoConverter {

    private DtoConverter() {
        // do not instantiate
    }

    static QrBill toDtoQrBill(Bill bill) {
        if (bill == null)
            return null;

        QrBill dto = new QrBill();
        dto.setVersion(bill.getVersion().name());
        dto.setAmount(bill.getAmount());
        dto.setCurrency(bill.getCurrency());
        dto.setAccount(bill.getAccount());
        dto.setCreditor(toDtoAddress(bill.getCreditor()));
        dto.setReference(bill.getReference());
        dto.setUnstructuredMessage(bill.getUnstructuredMessage());
        dto.setBillInformation(bill.getBillInformation());
        dto.setAlternativeSchemes(toDtoSchemes(bill.getAlternativeSchemes()));
        dto.setDebtor(toDtoAddress(bill.getDebtor()));
        dto.setFormat(toDtoBillFormat(bill.getFormat()));
        dto.setCharacterSet(toDtoCharacterSet(bill.getCharacterSet()));
        return dto;
    }

    static Bill fromDtoQrBill(QrBill dto) {
        if (dto == null)
            return null;

        Bill bill = new Bill();
        bill.setVersion(net.codecrete.qrbill.generator.Bill.Version.valueOf(dto.getVersion()));
        bill.setAmount(dto.getAmount());
        bill.setCurrency(dto.getCurrency());
        bill.setAccount(dto.getAccount());
        bill.setCreditor(fromDtoAddress(dto.getCreditor()));
        bill.setReference(dto.getReference());
        bill.setUnstructuredMessage(dto.getUnstructuredMessage());
        bill.setBillInformation(dto.getBillInformation());
        bill.setAlternativeSchemes(fromDtoSchemes(dto.getAlternativeSchemes()));
        bill.setDebtor(fromDtoAddress(dto.getDebtor()));
        bill.setFormat(fromDtoBillFormat(dto.getFormat()));
        bill.setCharacterSet(fromDtoCharacterSet(dto.getCharacterSet()));
        return bill;
    }

    @SuppressWarnings({"java:S1874", "deprecation"})
    private static Address toDtoAddress(net.codecrete.qrbill.generator.Address address) {
        if (address == null)
            return null;

        Address dto = new Address();
        dto.setAddressType(convertEnum(address.getType(), Address.AddressTypeEnum.class));
        dto.setName(address.getName());
        dto.setAddressLine1(address.getAddressLine1());
        dto.setAddressLine2(address.getAddressLine2());
        dto.setStreet(address.getStreet());
        dto.setHouseNo(address.getHouseNo());
        dto.setPostalCode(address.getPostalCode());
        dto.setTown(address.getTown());
        dto.setCountryCode(address.getCountryCode());
        return dto;
    }

    @SuppressWarnings({"java:S1874", "deprecation"})
    private static net.codecrete.qrbill.generator.Address fromDtoAddress(Address dto) {
        if (dto == null)
            return null;

        net.codecrete.qrbill.generator.Address address = new net.codecrete.qrbill.generator.Address();
        address.setName(dto.getName());
        if (dto.getAddressLine1() != null)
            address.setAddressLine1(dto.getAddressLine1());
        if (dto.getAddressLine2() != null)
            address.setAddressLine2(dto.getAddressLine2());
        if (dto.getStreet() != null)
            address.setStreet(dto.getStreet());
        if (dto.getHouseNo() != null)
            address.setHouseNo(dto.getHouseNo());
        if (dto.getPostalCode() != null)
            address.setPostalCode(dto.getPostalCode());
        if (dto.getTown() != null)
            address.setTown(dto.getTown());
        address.setCountryCode(dto.getCountryCode());
        return address;
    }

    static BillFormat toDtoBillFormat(net.codecrete.qrbill.generator.BillFormat format) {
        if (format == null)
            return null;

        BillFormat dto = new BillFormat();
        dto.setOutputSize(toDtoOutputSize(format.getOutputSize()));
        dto.setLanguage(convertEnum(format.getLanguage(), BillFormat.LanguageEnum.class));
        dto.setSeparatorType(convertEnum(format.getSeparatorType(), BillFormat.SeparatorTypeEnum.class));
        dto.setFontFamily(format.getFontFamily());
        dto.setGraphicsFormat(convertEnum(format.getGraphicsFormat(), BillFormat.GraphicsFormatEnum.class));
        return dto;
    }

    static net.codecrete.qrbill.generator.BillFormat fromDtoBillFormat(BillFormat dto) {
        if (dto == null)
            return null;

        net.codecrete.qrbill.generator.BillFormat format = new net.codecrete.qrbill.generator.BillFormat();
        format.setOutputSize(fromDtoOutputSize(dto.getOutputSize()));
        format.setLanguage(convertEnum(dto.getLanguage(), Language.class));
        format.setSeparatorType(convertEnum(dto.getSeparatorType(), SeparatorType.class));
        format.setFontFamily(dto.getFontFamily());
        format.setGraphicsFormat(convertEnum(dto.getGraphicsFormat(), GraphicsFormat.class));
        return format;
    }

    @SuppressWarnings("java:S1168")
    private static List<AlternativeScheme> toDtoSchemes(net.codecrete.qrbill.generator.AlternativeScheme[] alternativeSchemes) {
        if (alternativeSchemes == null)
            return null;

        List<AlternativeScheme> dto = new ArrayList<>();
        for (net.codecrete.qrbill.generator.AlternativeScheme scheme : alternativeSchemes) {
            AlternativeScheme dtoScheme = null;
            if (scheme != null) {
                dtoScheme = new AlternativeScheme();
                dtoScheme.setName(scheme.getName());
                dtoScheme.setInstruction(scheme.getInstruction());
            }
            dto.add(dtoScheme);
        }
        return dto;
    }

    @SuppressWarnings("java:S1168")
    private static net.codecrete.qrbill.generator.AlternativeScheme[] fromDtoSchemes(List<AlternativeScheme> dto) {
        if (dto == null)
            return null;

        net.codecrete.qrbill.generator.AlternativeScheme[] schemes
                = new net.codecrete.qrbill.generator.AlternativeScheme[dto.size()];
        for (int i = 0; i < dto.size(); i++) {
            AlternativeScheme dtoScheme = dto.get(i);
            if (dtoScheme != null) {
                net.codecrete.qrbill.generator.AlternativeScheme scheme
                        = new net.codecrete.qrbill.generator.AlternativeScheme();
                scheme.setInstruction(dtoScheme.getInstruction());
                schemes[i] = scheme;
            }
        }

        return schemes;
    }

    private static ValidationMessage toDtoValidationMessage(net.codecrete.qrbill.generator.ValidationMessage msg) {
        if (msg == null)
            return null;

        ValidationMessage dto = new ValidationMessage();
        dto.setType(convertEnum(msg.getType(), ValidationMessage.TypeEnum.class));
        dto.setField(msg.getField());
        dto.setMessageKey(msg.getMessageKey());
        if (msg.getMessageParameters() != null)
            dto.setMessageParameters(Arrays.asList(msg.getMessageParameters()));
        return dto;
    }

    static List<ValidationMessage> toDtoValidationMessageList(List<net.codecrete.qrbill.generator.ValidationMessage> list) {
        List<ValidationMessage> dtoList = new ArrayList<>(list.size());
        for (net.codecrete.qrbill.generator.ValidationMessage msg : list) {
            dtoList.add(toDtoValidationMessage(msg));
        }

        return dtoList;
    }

    /**
     * Converts an enum value to the enum constant of the same name in another enum type.
     *
     * @param value      the enum value (or {@code null})
     * @param targetType the target enum type
     * @return the converted value, or {@code null} if {@code value} is {@code null}
     */
    private static <E extends Enum<E>> E convertEnum(Enum<?> value, Class<E> targetType) {
        if (value == null)
            return null;
        return Enum.valueOf(targetType, value.name());
    }

    // The API's QR_BILL_WITH_HORIZONTAL_LINE is called QR_BILL_EXTRA_SPACE in the library.
    // The library's QR_CODE_WITH_QUIET_ZONE is not offered by the API.

    private static BillFormat.OutputSizeEnum toDtoOutputSize(OutputSize outputSize) {
        if (outputSize == null)
            return null;
        return switch (outputSize) {
            case A4_PORTRAIT_SHEET -> BillFormat.OutputSizeEnum.A4_PORTRAIT_SHEET;
            case QR_BILL_ONLY -> BillFormat.OutputSizeEnum.QR_BILL_ONLY;
            case QR_BILL_EXTRA_SPACE -> BillFormat.OutputSizeEnum.QR_BILL_WITH_HORIZONTAL_LINE;
            case QR_CODE_ONLY -> BillFormat.OutputSizeEnum.QR_CODE_ONLY;
            case PAYMENT_PART_ONLY -> BillFormat.OutputSizeEnum.PAYMENT_PART_ONLY;
            case QR_CODE_WITH_QUIET_ZONE -> throw new IllegalArgumentException("Output size not supported by API: " + outputSize);
        };
    }

    private static OutputSize fromDtoOutputSize(BillFormat.OutputSizeEnum outputSize) {
        if (outputSize == null)
            return null;
        return switch (outputSize) {
            case A4_PORTRAIT_SHEET -> OutputSize.A4_PORTRAIT_SHEET;
            case QR_BILL_ONLY -> OutputSize.QR_BILL_ONLY;
            case QR_BILL_WITH_HORIZONTAL_LINE -> OutputSize.QR_BILL_EXTRA_SPACE;
            case QR_CODE_ONLY -> OutputSize.QR_CODE_ONLY;
            case PAYMENT_PART_ONLY -> OutputSize.PAYMENT_PART_ONLY;
        };
    }

    private static CharacterSet toDtoCharacterSet(SPSCharacterSet characterSet) {
        if (characterSet == null)
            return null;
        return CharacterSet.fromValue(characterSet.name().replace('_', '-').toLowerCase());
    }

    private static SPSCharacterSet fromDtoCharacterSet(CharacterSet characterSet) {
        if (characterSet == null)
            return null;
        return SPSCharacterSet.valueOf(characterSet.name().replace('-', '_').toUpperCase());
    }
}
