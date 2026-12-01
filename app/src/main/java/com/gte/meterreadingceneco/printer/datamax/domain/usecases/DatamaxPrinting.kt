package com.gte.meterreadingceneco.printer.datamax.domain.usecases

import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateClass
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.TimeToday
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import com.gte.meterreadingceneco.main_feature.presentation.util.DecimalFormatToFour
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import honeywell.printer.DocumentExPCL_LP
import honeywell.printer.ParametersExPCL_LP
import honeywell.printer.ParametersExPCL_LP.BarcodeExPCL_LP
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.DecimalFormat

open class DatamaxPrinting {

    //region PRINT READING
    fun printReading(
        account: Account,
        routesViewModel: RoutesViewModel,
        rateSegment: List<RateSegmentModel>,
        kwh: Double,
        rateCharges: List<RatesChargeEntity>,
        datamaxPrinter: DatamaxPrinter,
        data2306List: List<Data2306And7>
    ) {
        val helperClass = HelperClass()
        val printData: ByteArray
        val docExPCL_LP = DocumentExPCL_LP(3) //Line Print mode. “3” is the font index.
        val paramExPCL_LP = ParametersExPCL_LP()

        paramExPCL_LP.isBold = true
        printHeader(docExPCL_LP, paramExPCL_LP, account, routesViewModel, kwh)
        printHeaderReading(docExPCL_LP, account, datamaxPrinter)
        printComponentRate(
            docExPCL_LP,
            paramExPCL_LP,
            account,
            datamaxPrinter,
            rateSegment,
            rateCharges
        )

        val paramFont = ParametersExPCL_LP()
        paramFont.fontIndex = 2

        docExPCL_LP.writeText("")
        if (account.TotalArrearsAmount > 0.0 || account.ConsumerDeposit > 0.00) {
            val powerBill = helperClass.decimalPlaces(account.PowerBillAmount, true)
            val totalCurrentDue = datamaxPrinter.constructText46(
                "TOTAL CURRENT DUE", helperClass.decimalFormat(powerBill)
            )

            docExPCL_LP.writeText(totalCurrentDue, paramFont)
        }

        if (account.TotalArrearsAmount > 0.0) {
            val arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
            val arrearsFont = ParametersExPCL_LP()
            arrearsFont.fontIndex = 2
            val arrText = datamaxPrinter.constructText46("Add: Arrears", "  $arrears")
            docExPCL_LP.writeText(arrText,arrearsFont)
            docExPCL_LP.writeText("")
        }

        if (account.ConsumerDeposit > 0.00) {
            docExPCL_LP.writeText("Less: ")
            val deposit = helperClass.decimalFormat(account.ConsumerDeposit)
            val depositText =
                datamaxPrinter.constructText46("  ${ConstantData.ADVANCEPAYMENT}", "  $deposit")
            docExPCL_LP.writeText(depositText)
        }

        val totalBill = helperClass.decimalPlaces(account.TotalBillAmount, true)
        docExPCL_LP.writeText("")

        paramFont.isBold = true
        val totalAmtPayable = datamaxPrinter.constructText46(
            "TOTAL AMOUNT PAYABLE",
            helperClass.decimalFormat(totalBill)
        )
        docExPCL_LP.writeText(totalAmtPayable, paramFont)

        print2306And2307(data2306List,docExPCL_LP,datamaxPrinter)

        printTextForAgentReceipt(docExPCL_LP, account, routesViewModel, false)
        docExPCL_LP.writeText("")

        docExPCL_LP.writeBarCode(
            BarcodeExPCL_LP.Code128,
            account.AccountID.toString(),
            true,
            50,
        )

        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        printData = docExPCL_LP.documentData
        runBlocking {
            launch {
                datamaxPrinter.printText(printData)
            }
        }
    }
    //endregion

    //region PRINT HEADER
    fun printHeader(
        docExPCL_LP: DocumentExPCL_LP,
        paramExPCL_LP: ParametersExPCL_LP,
        account: Account,
        routesViewModel: RoutesViewModel,
        kwh: Double
    ) {
        val dateClass = DateClass()
        val helperClass = HelperClass()
        val paramHeader = ParametersExPCL_LP()
        val fontCenecoTitle = ParametersExPCL_LP()
        paramHeader.fontIndex = 2
        paramHeader.isBold = true

        fontCenecoTitle.fontIndex = 1
        fontCenecoTitle.isBold = true
        //docExPCL_LP.defaultFont = ""
        docExPCL_LP.writeText("  ${ConstantData.CENECO_TITLE}", fontCenecoTitle)
        docExPCL_LP.writeText("       ${ConstantData.CENECO_ADDRES}", paramExPCL_LP)
        docExPCL_LP.writeText("            ${ConstantData.CENECO_NUMBER}", paramExPCL_LP)
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("")
        docExPCL_LP.characterRemap = DocumentExPCL_LP.CharacterSetExPCL.PCLineDraw
        //paramExPCL_LP.fontIndex = 5
        docExPCL_LP.writeText(
            "                ${ConstantData.SOA}                    ",
            paramHeader
        )
        docExPCL_LP.writeText("=======================================================")
        docExPCL_LP.writeText("Account No: ${account.AccountID}", paramHeader)
        docExPCL_LP.writeText(account.ConsumerName, paramHeader)
        docExPCL_LP.writeText(account.BillingAddress)
        //docExPCL_LP.writeText("Meter No      : ${account.MeterSerialNo}")
        docExPCL_LP.writeText("Meter Brand Serial No   : ${account.MeterSerialNo}")

        routesViewModel.routeAssignment?.let { r ->
            val d = dateClass.formatDate(
                ConstantData.DATE_PATTERN_1,
                ConstantData.DATE_PATTERN_3, account.DueDate!!
            )
            val billMonth = helperClass.getBillMonth(r.BillMonth)
            docExPCL_LP.writeText("Route Code    : ${r.RouteCode}  ${r.RouteNameAndZone}")
            docExPCL_LP.writeText("Bill Month    : $billMonth")
            docExPCL_LP.writeText("Due Date      : $d")
            docExPCL_LP.writeText("Time Printed  : ${TimeToday().getTime()}")
            docExPCL_LP.writeText("Meter Reader  : ${r.ReaderName}")
            docExPCL_LP.writeText("Consumer Type : ${account.SubClassification}")
        }

        docExPCL_LP.writeText("Coreloss      : ${account.Coreloss}")
        docExPCL_LP.writeText("Multiplier    : ${account.Multiplier}")
        docExPCL_LP.writeText("kWh Used      : $kwh")
    }
    //endregion

    //region PRINT HEADER READING
    fun printHeaderReading(
        docExPCL_LP: DocumentExPCL_LP,
        account: Account, datamax: DatamaxPrinter
    ) {
        docExPCL_LP.writeText("--------------------------------------------------------")
        docExPCL_LP.writeText("  Date          Pres           Prev        Diff Reading")
        val pres = account.PresentReading.toString()
        val prev = account.PrevReading.toString()
        val diff = account.Consumption.toString()
        val dateRead = DateToday().splitDate(account.DateRead!!)
        val spaceChars1 = 20 - dateRead.length - pres.length
        val spaceChars2 = 20 - prev.length - diff.length

        var paddingSpaceChars1 = " "
        for (i in 0 until spaceChars1) {
            paddingSpaceChars1 = "$paddingSpaceChars1 "
        }
        var paddingSpaceChars2 = " "
        for (i in 0 until spaceChars2) {
            paddingSpaceChars2 = "$paddingSpaceChars2 "
        }

        val leftText = dateRead + paddingSpaceChars1 + account.PresentReading.toString()
        val rightText =
            account.PrevReading.toString() + paddingSpaceChars2 + account.Consumption.toString()
        val text = datamax.constructText(leftText, rightText)
        docExPCL_LP.writeText(text)
        docExPCL_LP.writeText("--------------------------------------------------------")
    }
    //endregion

    //region PRINT RATE COMPONENT
    @Suppress("UNUSED_PARAMETER")
    fun printComponentRate(
        docExPCL_LP: DocumentExPCL_LP,
        paramExPCL_LP: ParametersExPCL_LP,
        account: Account,
        datamax: DatamaxPrinter,
        rateSegment: List<RateSegmentModel>,
        rateCharges: List<RatesChargeEntity>
    ) {
        val helperClass = HelperClass()
        val fourDecimalFormat = DecimalFormatToFour()
        val paramFont = ParametersExPCL_LP()
        paramFont.fontIndex = 2
        paramFont.isBold = true
        for (segment in rateSegment) {
            val components = rateCharges.filter { c ->
                c.RateSegmentCode == segment.RateSegmentCode
            }

            if (components.isNotEmpty()) {
                docExPCL_LP.writeText(segment.RateSegmentName, paramFont)
            }

            //sub total
            var st = 0.0
            val dfa = DecimalFormat("0.0000")
            for (c in components) {
                var cName = c.ComponentDetail
                if (cName.length > 25) {
                    cName = helperClass.adjustLongText(cName)
                }

                val rateAmount = if (c.Amount == 0.0) {
                    ""
                } else {
                    dfa.format(c.Amount)
                }
                val chargeAmount = if (c.ChargeAmount < 1000.0) {
                    dfa.format(c.ChargeAmount)
                } else {
                    fourDecimalFormat.decimalFormat(c.ChargeAmount)
                }

                var spaceChars = 20 - rateAmount.length - chargeAmount.length

                st += c.ChargeAmount
                if (c.RateComponent.trim().uppercase() == ConstantData.SCD_COMPONENT) {
                    if (account.IsSenior) {
                        st -= account.SeniorDiscount
                        val strDiscount =
                            "(${fourDecimalFormat.decimalFormat(account.SeniorDiscount)})"
                        spaceChars = 20 - rateAmount.length - strDiscount.length
                    }
                }

                if (c.RateComponent.trim().uppercase() == ConstantData.LRD_COMPONENT) {
                    if (account.IsLifeLiner) {
                        st -= account.LifeLineDiscount
                        val strDiscount =
                            "(${fourDecimalFormat.decimalFormat(account.LifeLineDiscount)})"
                        spaceChars = 20 - rateAmount.length - strDiscount.length
                    }
                }

                var paddingSpaceChars = " "
                for (i in 0 until spaceChars) {
                    paddingSpaceChars = "$paddingSpaceChars "
                }

                var rightText2 = rateAmount + paddingSpaceChars + chargeAmount

                // compose string interpolation for senior life line discount
                if (c.RateComponent.trim().uppercase() == ConstantData.SCD_COMPONENT) {
                    if (account.IsSenior) {
                        rightText2 = rateAmount + paddingSpaceChars + "(${
                            fourDecimalFormat.decimalFormat(account.SeniorDiscount)
                        })"
                    }
                }

                if (c.RateComponent.trim().uppercase() == ConstantData.LRD_COMPONENT) {
                    if (account.IsLifeLiner) {
                        rightText2 = rateAmount + paddingSpaceChars + "(${
                            fourDecimalFormat.decimalFormat(account.LifeLineDiscount)
                        })"
                    }
                }

                val text1 = datamax.constructText(" $cName", rightText2)
                docExPCL_LP.writeText(text1)
            }

            var subTotal = if (st < 1000.0) {
                dfa.format(st)
            } else {
                fourDecimalFormat.decimalFormat(st)
            }

            if (st < 0.0) {
                subTotal = "(${fourDecimalFormat.decimalFormat(st).replace("-", "")})"
            }

            if (components.isNotEmpty()) {
                val rightText1 = datamax.constructText47Space(" ", "Sub Total $subTotal")
                docExPCL_LP.writeText(rightText1, paramFont)
            }
        }
    }
    //endregion

    //region printTextForAgentReceipt
    fun printTextForAgentReceipt(
        docExPCL_LP: DocumentExPCL_LP,
        account: Account,
        routesViewModel: RoutesViewModel,
        isExport: Boolean
    ) {
        val helperClass = HelperClass()
        val paramHeader = ParametersExPCL_LP()
        paramHeader.fontIndex = 2
        paramHeader.isBold = true
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("--------------------------------------------------------")
        docExPCL_LP.writeText("      Reserved for authorized collecting agents")
        docExPCL_LP.writeText("")
        docExPCL_LP.writeText("Account No         : ${account.AccountID}", paramHeader)
        docExPCL_LP.writeText("Account Name       : ${account.ConsumerName}", paramHeader)
        routesViewModel.routeAssignment?.let { r ->
            val billMonth = helperClass.getBillMonth(r.BillMonth)
            docExPCL_LP.writeText("Billing Month          : $billMonth")
            val totalBill = helperClass.decimalPlaces(account.TotalBillAmount, true)
            if (isExport) {
                val netExportAmount = if (account.NetBillAmount == 0.0) {
                    helperClass.decimalFormat(account.NetBillAmount)
                } else {
                    val netExport = helperClass.decimalPlaces(account.NetBillAmount, true)
                    helperClass.decimalFormat(netExport)
                }

                docExPCL_LP.writeText("TOTAL AMOUNT PAYABLE   : $netExportAmount")
            } else {
                docExPCL_LP.writeText(
                    "TOTAL AMOUNT PAYABLE   : ${
                        helperClass.decimalFormat(
                            totalBill
                        )
                    }"
                )
            }
            val d = DateClass().formatDate(
                ConstantData.DATE_PATTERN_1,
                ConstantData.DATE_PATTERN_3,
                account.DueDate!!
            )
            docExPCL_LP.writeText("Due Date               : $d")
            docExPCL_LP.writeText(account.BillingAddress)
        }
    }
    //endregion

    open fun print2306And2307(
        data2306List: List<Data2306And7>,
        docExPCL_LP: DocumentExPCL_LP,
        datamax: DatamaxPrinter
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
            docExPCL_LP.writeText("")
            //val titleText = "Tax Code" + paddingSpaceChars + "Amount"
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


