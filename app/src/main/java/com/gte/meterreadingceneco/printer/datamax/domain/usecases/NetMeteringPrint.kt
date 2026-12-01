package com.gte.meterreadingceneco.printer.datamax.domain.usecases

import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.use_case.KwhUseUseCase
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import com.gte.meterreadingceneco.main_feature.presentation.util.DecimalFormatToFour
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import honeywell.printer.DocumentExPCL_LP
import honeywell.printer.ParametersExPCL_LP
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.DecimalFormat
import javax.inject.Inject

class NetMeteringPrint @Inject constructor(): DatamaxPrinting() {

    @Inject
    lateinit var kwhUsedUseCase: KwhUseUseCase
    fun printNetMeteringReading(
        account: Account,
        routesViewModel: RoutesViewModel,
        rateSegment: List<RateSegmentModel>,
        kwh: Double,
        rateCharges: List<RatesChargeEntity>,
        datamax: DatamaxPrinter,
        exportReading: List<ExportRateComputation>,
        data2306List: List<Data2306And7>
    ) {
        val helperClass = HelperClass()
        val docExPCL_LP = DocumentExPCL_LP(3) //Line Print mode. “3” is the font index.
        val paramExPCL_LP = ParametersExPCL_LP()
        paramExPCL_LP.isBold = true
        printHeader(docExPCL_LP, paramExPCL_LP, account, routesViewModel, kwh)
        docExPCL_LP.writeText("Net-Metering Customer - IMPORT BILL")
        printHeaderReading(docExPCL_LP, account, datamax)
        printComponentRate(
            docExPCL_LP,
            paramExPCL_LP,
            account,
            datamax,
            rateSegment,
            rateCharges
        )

        val paramFont = ParametersExPCL_LP()
        paramFont.fontIndex = 2
        paramFont.isBold = true
        docExPCL_LP.writeText("")
        if (account.TotalArrearsAmount > 0.0) {
            val powerBill = helperClass.decimalPlaces(account.PowerBillAmount, true)
            val totalCurrentDue = datamax.constructText46(
                "TOTAL CURRENT DUE",
                "  " + helperClass.decimalFormat(powerBill)
            )
            docExPCL_LP.writeText(totalCurrentDue, paramFont)

            var arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
            if (account.TotalArrearsAmount == 0.0) {
                arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
            }

            val arrearsFont = ParametersExPCL_LP()
            arrearsFont.fontIndex = 2
            val arrText = datamax.constructText46("Add: Arrears", "  $arrears")
            docExPCL_LP.writeText(arrText,arrearsFont)
            docExPCL_LP.writeText("")
        }

        val totalBill = helperClass.decimalPlaces(account.TotalBillAmount, true)

        val totalBillStr =
            datamax.constructText46("Total Bill Amount", helperClass.decimalFormat(totalBill))
        docExPCL_LP.writeText(totalBillStr, paramFont)
        docExPCL_LP.writeText("")

        printExportBreakdown(
            docExPCL_LP = docExPCL_LP,
            account = account,
            routesViewModel = routesViewModel,
            datamax = datamax,
            exportReading = exportReading,
            data2306List = data2306List
        )
    }

    //region Print Export Breakdown
    private fun printExportBreakdown(
        docExPCL_LP: DocumentExPCL_LP,
        account: Account,
        datamax: DatamaxPrinter,
        routesViewModel: RoutesViewModel,
        exportReading: List<ExportRateComputation>,
        data2306List: List<Data2306And7>
    ) {
        val helperClass = HelperClass()
        val fourDecimalFormat = DecimalFormatToFour()

        val paramFont = ParametersExPCL_LP()
        paramFont.fontIndex = 2
        paramFont.isBold = true

        docExPCL_LP.writeText("EXPORT BILL", paramFont)
        docExPCL_LP.writeText("--------------------------------------------------------")
        docExPCL_LP.writeText("  Date          Pres            Prev              KWH")
        val dateRead = DateToday().splitDate(account.DateRead!!)
        val kwhExport = kwhUsedUseCase.getKwhUsed(account, true)
            //helperClass.getKwh(account, true)
        val spaceCharsExport1 =
            20 - dateRead.length - account.PresExportReading.toString().length
        val spaceCharsExport2 =
            20 - account.PrevExportReading.toString().length - kwhExport.toString().length
        var paddingSpaceCharsExport1 = " "
        for (i in 0 until spaceCharsExport1) {
            paddingSpaceCharsExport1 = "$paddingSpaceCharsExport1 "
        }
        var paddingSpaceCharsExport2 = " "
        for (i in 0 until spaceCharsExport2) {
            paddingSpaceCharsExport2 = "$paddingSpaceCharsExport2 "
        }

        val leftTextExport =
            dateRead + paddingSpaceCharsExport1 + account.PresExportReading.toString()
        val rightTextExport =
            account.PrevExportReading.toString() + paddingSpaceCharsExport2 + kwhExport.toString()
        val reading = datamax.constructText(leftTextExport, rightTextExport)
        docExPCL_LP.writeText(reading)
        docExPCL_LP.writeText("--------------------------------------------------------")
        docExPCL_LP.writeText("Customer Charge to DU")

        val df = DecimalFormat("0.0000")

        //region MARK : loop rate component for printing
        for (c in exportReading) {

            var cDetail = c.ComponentDetail
            if (cDetail.length > 25) {
                cDetail = helperClass.adjustLongText(cDetail)
            }


            val rateAmount = if (c.Amount == 0.0) {
                ""
            } else {
                df.format(c.Amount)
            }
            val chargeAmount = if (c.ChargeAmount < 1000.0) {
                df.format(c.ChargeAmount)
            } else {
                fourDecimalFormat.decimalFormat(c.ChargeAmount)
            }
            val spaceChars = 20 - rateAmount.length - chargeAmount.length
            var paddingSpaceChars = " "
            for (i in 0 until spaceChars) {
                paddingSpaceChars = "$paddingSpaceChars "
            }

            val rightText: String = if (c.NumberSign == 1) {
                rateAmount + paddingSpaceChars + chargeAmount
            } else {
                "$rateAmount$paddingSpaceChars($chargeAmount)"
            }

            val rateStr = datamax.constructText(" $cDetail", rightText)
            docExPCL_LP.writeText(rateStr)
        }
        //endregion

        //region MARK : PRINT EXPORT DEPOSIT NEXT TO RATE COMPONENT
        var exportDeposit = account.Extra4 ?: "0.0000"
        if (exportDeposit.isEmpty()) {
            exportDeposit = "0.0000"
        }

        if (exportDeposit.toDouble() > 0.0) {
            var exportDepositStr = fourDecimalFormat.decimalFormat(exportDeposit.toDouble())
            if (exportDeposit.toDouble() > 0.0) {
                exportDepositStr = fourDecimalFormat.decimalFormat(exportDeposit.toDouble())
            }
            val spaceChars = 20 - "      ".length - exportDepositStr.length
            var paddingSpaceChars = " "
            for (i in 0 until spaceChars) {
                paddingSpaceChars = "$paddingSpaceChars "
            }

            val rightText = "      $paddingSpaceChars$exportDepositStr"
            val depositStr = datamax.constructText(" Export Deposit", rightText)
            docExPCL_LP.writeText(depositStr)
        }

        docExPCL_LP.writeText("")
        //endregion

        val amountExportDue = helperClass.decimalPlaces(account.AmountExportDue, true)
        val newFormatAmountExportDue = if (amountExportDue < 1000.0) {
            df.format(amountExportDue)
        } else {
            helperClass.decimalFormat(amountExportDue)
        }
        val exportAmount =
            datamax.constructText46("TOTAL EXPORT AMOUNT", newFormatAmountExportDue)
        paramFont.isBold = false
        docExPCL_LP.writeText(exportAmount, paramFont)
        if (account.ConsumerDeposit > 0.00) {
            var deposit = helperClass.decimalFormat(account.ConsumerDeposit)
            if (account.ConsumerDeposit == 0.0) {
                deposit = helperClass.decimalFormat(account.ConsumerDeposit)
            }
            docExPCL_LP.writeText("Less: ")
            val ap = datamax.constructText46("  ${ConstantData.ADVANCEPAYMENT}", deposit)
            docExPCL_LP.writeText(ap, paramFont)
        }

        docExPCL_LP.writeText("")
        val netExportAmount = if (account.NetBillAmount == 0.0) {
            helperClass.decimalFormat(account.NetBillAmount)
        } else {
            val netExport = helperClass.decimalPlaces(account.NetBillAmount, true)
            helperClass.decimalFormat(netExport)
        }

        paramFont.isBold = true
        val totalPayable = datamax.constructText46("TOTAL AMOUNT PAYABLE", netExportAmount)
        docExPCL_LP.writeText(totalPayable, paramFont)

        print2306And2307(data2306List,docExPCL_LP,datamax)


        //receipt
        printTextForAgentReceipt(docExPCL_LP, account, routesViewModel, true)
        docExPCL_LP.writeText("")
        //barcode
        docExPCL_LP.writeBarCode(
            ParametersExPCL_LP.BarcodeExPCL_LP.Code128,
            account.AccountID.toString(),
            true,
            50
        )
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        val printData = docExPCL_LP.documentData
        runBlocking {
            launch {
                datamax.printText(printData)
            }
        }
    }
    //endregion
    override fun print2306And2307(
        data2306List: List<Data2306And7>,
        docExPCL_LP: DocumentExPCL_LP,
        datamax: DatamaxPrinter,
    ) {
        val paramFont = ParametersExPCL_LP()
        paramFont.fontIndex = 2
        paramFont.isBold = true

        if(data2306List.isNotEmpty()){
            docExPCL_LP.writeText("")
            docExPCL_LP.writeText("")
            docExPCL_LP.writeText("")
            docExPCL_LP.writeText("TAX INFORMATION", paramFont)
            docExPCL_LP.writeText("")
            val titleText = datamax.constructText30Space("Tax Code","Amount")
            docExPCL_LP.writeText(titleText, paramFont)
            //docExPCL_LP.writeText("")
        }

        for (data in data2306List) {
            paramFont.isBold = false
            val amount = "${data.amount}"
            val text = datamax.constructText30Space(data.taxCode,amount)
            docExPCL_LP.writeText(text, paramFont)
        }

        if(data2306List.isNotEmpty()){
            docExPCL_LP.writeText("")
            docExPCL_LP.writeText("")
        }
    }
}