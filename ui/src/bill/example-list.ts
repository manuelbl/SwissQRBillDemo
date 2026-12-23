//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

import { QrBill } from "../qrbill-api/qrbill";

/**
 * QR bill examples consisting of bill data and bill ID.
 */
export class Example {
  bill: QrBill;
  billID: string;

  constructor(bill: QrBill, billID: string) {
    this.bill = bill;
    this.billID = billID;
  }
}

const createExamples = () => {

  const e1 = new Example(
    {
      version: 'V2_0',
      currency: 'CHF',
      amount: 100,
      account: 'CH9300762011623852957',
      creditor: {
        name: 'Lea Simmen',
        street: 'Weinbergstrasse',
        houseNo: '31',
        postalCode: '5502',
        town: 'Hunzenschwil',
        countryCode: 'CH'
      },
      reference: '',
      unstructuredMessage: '',
      billInformation: '',
      debtor: {
        name: '',
        street: '',
        houseNo: '',
        postalCode: '',
        town: '',
        countryCode: ''
      },
      format: {
        language: 'de',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxdjcFuwjAQRH-l2nNc2Y4CJde0VQ6IIgWpF18MbBNLzjp4nVJA_HuT9tRqLqMZvZkbfGJkFwhKlcFHiL1NUN7AW2pH2yKUcETIIIxpGFPjrnNyimLvvBeB_GXqGAcbbQpxdxl-AMsdHoV3hOLsUif44JhDZLhnE7vDr-kCmm1lSGopDSlDVb3KpVwutFRqofOnQq-KpaHG0BrtQ-P6HsnQOzraY2w5RcuMhvIJLQqpDdUjXZH40J2dn-cM_ZWS8nH-qurX_9XmbfNrXrbPcP8G89ldqw~~'
  );

  const e2 = new Example(
    {
      version: 'V2_0',
      account: 'CH950020620610572901J',
      creditor: {
        name: 'Gromion SA',
        street: 'Avenue Fornachon',
        houseNo: '34',
        countryCode: 'CH',
        postalCode: '2034',
        town: 'Peseux'
      },
      currency: 'CHF',
      amount: 371.2,
      reference: 'RF23T2083QFT2800291F',
      unstructuredMessage: '',
      billInformation: '',
      debtor: {
        name: 'Céline Pythoud',
        street: 'Chemin du Grand Record',
        houseNo: '42',
        countryCode: 'CH',
        postalCode: '1040',
        town: 'Échallens'
      },
      format: {
        language: 'fr',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxVTktOwzAQvUrkdYMcJ6VtdlUgRWwITZbemGTaWHLGwY5LQ9UDcBTO0YthwwrNaKR5T-9zIScwVmokebIgB20GMZH8QpTAoxNHIDk5GLIg2k2jm2r5GZB3E79JpWKNavachVEYMWnTzGOgO2F76GIlEeIPOfWxbaW12lhyXXhtA2cfQeqq4EgZpRwTjsXTZkn9d-83ocsV29DkmWPNcWf04PtF9Zbj9gToICq1QdH2GjmmGUdGw63AgjsHJ47_J10ld4wGpvx1LG7foVtUzVOvXeeBHgaJUeeinRHYRXtotfF4xnw3mnnp7avthVKA9i-gLl72HPclSxtG1-lr2bC1r79JyhD4WD2Q6w-s0XT9'
  );


  const e3 = new Example(
    {
      version: 'V2_0',
      account: 'CH450023023099999999A',
      creditor: {
        name: 'Schreinerei Habegger & Söhne',
        street: 'Uetlibergstrasse',
        houseNo: '138',
        countryCode: 'CH',
        postalCode: '8045',
        town: 'Zürich'
      },
      currency: 'EUR',
      amount: 287.3,
      reference: 'RF192320QF02T3234UI234',
      unstructuredMessage: 'Rechnungsnr. 10978 / Auftragsrnr. 3987',
      billInformation: '',
      debtor: {
        name: 'Simon Glarner',
        street: 'Bächliwis',
        houseNo: '55',
        countryCode: 'CH',
        postalCode: '8184',
        town: 'Bachenbülach'
      },
      format: {
        language: 'de',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxVjjtywjAQhq_iUZEKE_nBYNMREkKqEGyajBrZLJZmxJpIdghhuE3OkIrOF8s6jyLanS0-zX7_ntgrWKdrZJNgwLa13cmGTU7MSKxaWQGbsA2wAavbZt82mX7vyYv1C22MX6M50p-DvbSyqW1-3H8vSKdg4xuN4B90o3xXaudq69h5QLs5vFEEy5YzgTzkXGAgcLaIR5yHUd_p75sKzKhLZYFUNLyFLKCqwHpXXtZ9KgSBa2iMLsBWrrHSOSJBlAhMeDwS-NxdrC5Vrxf4v8JkPIwo-269-onRuxq9eyMtRQm86T5KZfRBO4EjMiVBEhOVpQIsuouRf9Zs9kiC1TxIwyjkT3Me5lEYxesHGsShVNhi5dAOvYCn48S79qbtlm6tnO1hlCZjumJ5y85f0NSHbw~~'
  );

  const e4 = new Example(
    {
      version: 'V2_0',
      account: 'CH1909000000690028219',
      creditor: {
        name: 'Croce Rossa Svizzera - Sezione del Sottoceneri',
        street: 'Via alla Campagna',
        houseNo: '9',
        countryCode: 'CH',
        postalCode: '6900',
        town: 'Lugano'
      },
      reference: '',
      unstructuredMessage: '',
      billInformation: '',
      debtor: {
        name: '',
        street: '',
        houseNo: '',
        postalCode: '',
        town: '',
        countryCode: ''
      },
      currency: 'CHF',
      format: {
        language: 'it',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxdTjFuwzAM_IrA2QJsD0Xs1W2RIUiDKuikhY1ZR4BCOpKcNg7y98rtFnIgcce74w0uFKIThrYq4EvCCRO0N_DIw4QDQQsuQQEypXFKxs0Lcg7603mvhf01c5FGDJgk7K_jQvcYj9Rr75j0t0tHHQ8uRgkR7kXW7uknR4DZdZbLuiwtV5a7ddWUTflXT3nWq7pqLJvMBDmQepcYUZmLm2cKqLQyNOevSfXklZGU8hFTcJY_HCr0HlWHpxEHRsvZaPG0vJkGZFnSLD92t359hLZv2__lZfcM9194H2bn'
  );

  const e5 = new Example(
    {
      version: 'V2_0',
      amount: 123949.75,
      currency: 'CHF',
      account: 'CH4431999123000889012',
      creditor: {
        name: 'Robert Schneider AG',
        street: 'Rue du Lac',
        houseNo: '1268/2/22',
        postalCode: '2501',
        town: 'Biel',
        countryCode: 'CH'
      },
      reference: '210000000003139471430009017',
      unstructuredMessage:
        'Instruction of 15.09.2019',
      billInformation: '//S1/01/20170309/11/10201409/20/14000000/22/36958/30/CH106017086/40/1020/41/3010',
      debtor: {
        name: 'Pia-Maria Rutschmann-Schnyder',
        street: 'Grosse Marktgasse',
        houseNo: '28',
        postalCode: '9400',
        town: 'Rorschach',
        countryCode: 'CH'
      },
      format: {
        language: 'en',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxVUMFu2zAM_RVD5zgiZSexcmvTrR2wAZndoy6qo8RCHSqT5G1Z0X8fnWKHUQcRfOR7fHwTP11MPpDY4kIcQzzbLLZvYrR0muzJia1wJBYiTPky5c7_mSs_Yvnix7EMNF4ZS-5io80hPl8vM3ywaXCHcvTkyl8-D2XqfUohJvG-4Nln95slRLffGQIFYAgN7Z7qukKtNaoKAJpGAypDnaE2vLiYi64fyPmDi8XdIxcnVxym4qvteVqtG6mk4na1Aua6926cGQ39_5ha13q5Wc3g5xv53tvym43eFu2UUz-cLVE5S11ZydBjDCm5gjte88lyyhKNIV3PW7fsqB9sP3xofW9bRhH-RYWstsF6tsNmNoa-UMpx6jNfuwjHAldL0EsFqA192j8YkrJDCSi5tIEKtESUyBfCmnMFkv9bsFVZrfWqkRXI3RPCeh5o1rKGW7-skREE8f4X8XeRUQ~~'
  );

  const e6 = new Example(
    {
      version: 'V2_0',
      currency: 'CHF',
      account: 'CH3709000000304442225',
      creditor: {
        name: 'Salvation Army Foundation Switzerland',
        street: '',
        houseNo: '',
        postalCode: '3000',
        town: 'Bern',
        countryCode: 'CH'
      },
      reference: '',
      unstructuredMessage: 'Donation to the Winterfest campaign',
      billInformation: '',
      debtor: {
        name: '',
        street: '',
        houseNo: '',
        postalCode: '',
        town: '',
        countryCode: ''
      },
      format: {
        language: 'fr',
        outputSize: 'qr-bill-only',
        separatorType: 'dashed-line-with-scissors'
      },
      characterSet: 'extended-latin',
    },
    'eJxdTsFugzAM_RXkM5FSYJrGbaOreuoqUWkXLlkxECk4zAndaNV_XzIu0_wsWX62n98NLshOW4Jyk0JneVQeyhsYRf2seoQSOoYU7Oyn2df6GplPFh_aGGHJLGHmcFKsvOXTMsVxq9yArTCaUHxpPwh31s5ZdnBPw-0Jv8MLqI9VQzKTsqFNQ9U-f5RP8jdyWRRFlmUPDdUhlbkoHxwmzzwuyc7O1K59HcSvyMFq21BELqPaCzJFwZX7i2q_-08d3g6xbC2tmt4mfsDkXZNH7tD55KzGSek-LL0et3D_AVrdamQ~'
  );

  return [e3, e2, e1, e4, e5, e6];
}

/**
 * List of QR bill examples (bill data and bill ID)
 */
 export const ExampleList = createExamples();
