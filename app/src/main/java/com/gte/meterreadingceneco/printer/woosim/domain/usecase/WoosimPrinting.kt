package com.gte.meterreadingceneco.printer.woosim.domain.usecase


import android.util.Log
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateClass
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.TimeToday
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import com.woosim.printer.WoosimCmd
import java.text.DecimalFormat

open class WoosimPrinting {

    //region PRINT READING
    fun printReading(
        account: Account,
        routesViewModel: RoutesViewModel,
        kwh:Double,
        rateSegment: List<RateSegmentModel>,
        rateCharges: List<RatesChargeEntity>,
        p: MobilePrinter,
        data2306List: List<Data2306And7>
    )
    {
        val helperClass = HelperClass()
        printHeader(p, account, routesViewModel, kwh)
        printHeaderReading(p, account)
        printRateComponent(rateSegment, rateCharges, p, account)

        p.printText("", WoosimCmd.ALIGN_LEFT)
        //Log.e("MRB","power bill: ${account.PowerBillAmount}")
        //Log.e("MRB","TOTAL AMOUNT PAYABLE: ${account.TotalBillAmount}")
        if(account.TotalArrearsAmount > 0.0 || account.ConsumerDeposit > 0.00) {
            val powerBill = helperClass.decimalPlaces(account.PowerBillAmount, true)
            p.printextBoldWith(
                "TOTAL CURRENT DUE", "  " + helperClass.decimalFormat(powerBill),
                WoosimCmd.ALIGN_LEFT, 2, 1
            )
        }

        //if has arrears create layout later
        if(account.TotalArrearsAmount > 0.0){
            val arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
            p.printextWith("Arrears", "  $arrears", WoosimCmd.ALIGN_LEFT,2)
            p.printText("", WoosimCmd.ALIGN_LEFT)
        }

        if(account.ConsumerDeposit > 0.00) {
            p.printText("Less: ", WoosimCmd.ALIGN_LEFT)
            val deposit = helperClass.decimalFormat(account.ConsumerDeposit)
            p.printextWith("  ${ConstantData.ADVANCEPAYMENT}", "  $deposit", WoosimCmd.ALIGN_LEFT, 2)
        }

        val totalBill =
            helperClass.decimalPlaces(account.TotalBillAmount, true)
        p.printText("", WoosimCmd.ALIGN_LEFT)
        p.printextBoldWith("TOTAL AMOUNT PAYABLE","  "+ helperClass.decimalFormat(totalBill),
            WoosimCmd.ALIGN_LEFT,2,2)
        print2306And2307(data2306List = data2306List,p)
        printBarWithAgentReceipt(p,account,routesViewModel,false)
        p.printBarCode(account.AccountID!!)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
    }

    fun printBarWithAgentReceipt(p: MobilePrinter, account: Account, routesViewModel: RoutesViewModel, isExport:Boolean) {
        val helperClass = HelperClass()
        p.printText("\n",WoosimCmd.ALIGN_LEFT)
        p.printText("------------------------------------------------",WoosimCmd.ALIGN_CENTER)
        p.printText("Reserved for authorized collecting agents\n",WoosimCmd.ALIGN_CENTER,1)
        p.boldPrintTextFont2("Account No             : ${account.AccountID}",WoosimCmd.ALIGN_LEFT,3)
        p.boldPrintTextFont2("Account Name           : ${account.ConsumerName}",WoosimCmd.ALIGN_LEFT,3)

        routesViewModel.routeAssignment?.let {
                r ->
            val billMonth = helperClass.getBillMonth(r.BillMonth)
            p.printText("Billing Month          : $billMonth",WoosimCmd.ALIGN_LEFT)
            val totalBill = helperClass.decimalPlaces(account.TotalBillAmount,true)
            if(isExport){
                val netExportAmount = if(account.NetBillAmount == 0.0) {
                    helperClass.decimalFormat(account.NetBillAmount)
                }else{
                    val netExport = helperClass.decimalPlaces(account.NetBillAmount,true)
                    helperClass.decimalFormat(netExport)
                }

                p.printText("TOTAL AMOUNT PAYABLE   : $netExportAmount",WoosimCmd.ALIGN_LEFT)
            }else {
                p.printText("TOTAL AMOUNT PAYABLE   : ${helperClass.decimalFormat(totalBill)}",WoosimCmd.ALIGN_LEFT)
            }

            val d = DateClass().formatDate(
                ConstantData.DATE_PATTERN_1,
                ConstantData.DATE_PATTERN_3,account.DueDate!!)
            p.printText("Due Date               : $d",WoosimCmd.ALIGN_LEFT)
            p.printText(account.BillingAddress,WoosimCmd.ALIGN_LEFT)
        }
    }

    //endregion

    //region PRINT HEADER 1
    fun printHeader(
        p: MobilePrinter,
        account: Account,
        routesViewModel: RoutesViewModel,
        kwh: Double
    ){
        p.printText("", WoosimCmd.ALIGN_CENTER)
        p.boldPrintTextFont2(ConstantData.CENECO_TITLE, WoosimCmd.ALIGN_CENTER,3)
        p.boldPrintTextFont2(ConstantData.CENECO_ADDRES, WoosimCmd.ALIGN_CENTER,3)
        p.boldPrintTextFont2(ConstantData.CENECO_NUMBER, WoosimCmd.ALIGN_CENTER,3)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
        p.boldPrintTextFont2(ConstantData.SOA, WoosimCmd.ALIGN_CENTER,3)
        p.boldPrintText("============================", WoosimCmd.ALIGN_LEFT)

        p.boldPrintTextFont2("Account No: ${account.AccountID}", WoosimCmd.ALIGN_LEFT,3)
        p.boldPrintTextFont2(account.ConsumerName, WoosimCmd.ALIGN_LEFT,3)
        p.printText(account.BillingAddress, WoosimCmd.ALIGN_LEFT)
        //p.printText("Meter No      : ${account.MeterSerialNo}", WoosimCmd.ALIGN_LEFT)
        p.printText("Meter Brand Serial No   : ${account.MeterSerialNo}", WoosimCmd.ALIGN_LEFT)

        routesViewModel.routeAssignment?.let {
                r ->
            val d = DateClass().formatDate(
                ConstantData.DATE_PATTERN_1,
                ConstantData.DATE_PATTERN_3,account.DueDate!!)
            val billMonth = HelperClass().getBillMonth(r.BillMonth)
            p.printText("Route Code    : ${r.RouteCode}  ${r.RouteNameAndZone}", WoosimCmd.ALIGN_LEFT)
            p.printText("Bill Month    : $billMonth", WoosimCmd.ALIGN_LEFT)
            p.printText("Due Date      : $d", WoosimCmd.ALIGN_LEFT)
            p.printText("Time Printed  : ${TimeToday().getTime()}", WoosimCmd.ALIGN_LEFT)
            p.printText("Meter Reader  : ${r.ReaderName}", WoosimCmd.ALIGN_LEFT)
            p.printText("Consumer Type : ${account.SubClassification}", WoosimCmd.ALIGN_LEFT)
        }

        p.printText("Coreloss      : ${account.Coreloss}", WoosimCmd.ALIGN_LEFT)
        p.printText("Multiplier    : ${account.Multiplier}", WoosimCmd.ALIGN_LEFT)
        p.printText("kWh Used      : $kwh", WoosimCmd.ALIGN_LEFT)
    }
    //endregion

    //region PRINT HEADER 2
    fun printHeaderReading(p: MobilePrinter, account: Account){
        p.printText("------------------------------------------------", WoosimCmd.ALIGN_CENTER)
        p.printText("Date         Pres         Prev    Diff Reading", WoosimCmd.ALIGN_CENTER)
        val dateRead = DateToday().splitDate(account.DateRead!!)

        val spaceChars1 = 20 - dateRead.length - account.PresentReading.toString().length
        val spaceChars2 = 20 - account.PrevReading.toString().length - account.Consumption.toString().length

        var paddingSpaceChars1 = " "
        for (i in 0 until spaceChars1) {
            paddingSpaceChars1 = "$paddingSpaceChars1 "
        }
        var paddingSpaceChars2 = " "
        for (i in 0 until spaceChars2) {
            paddingSpaceChars2 = "$paddingSpaceChars2 "
        }

        val leftText = dateRead + paddingSpaceChars1 + account.PresentReading.toString()
        val rightText = account.PrevReading.toString() + paddingSpaceChars2 + account.Consumption.toString()
        p.printextWith(leftText,rightText, WoosimCmd.ALIGN_CENTER,3)

        p.printText("------------------------------------------------", WoosimCmd.ALIGN_CENTER)
    }
    //endregion

    //region PRINT RATE COMPONENT
    fun printRateComponent(
        rateSegment: List<RateSegmentModel>,
        rateCharges: List<RatesChargeEntity>,
        p: MobilePrinter, account: Account
    )
    {
        val helperClass = HelperClass()
        val fourDecimalPlaces = FourDecimalPlaces()

        for (segment in rateSegment) {

            val components = rateCharges.filter { c ->
                c.RateSegmentCode == segment.RateSegmentCode
            }

            if(components.isNotEmpty()){
                p.boldPrintTextFont2(segment.RateSegmentName, WoosimCmd.ALIGN_LEFT,2)
            }

            //sub total
            var st = 0.0

            val dfa =  DecimalFormat("0.0000")
            for(c in components) {
                var cName = c.ComponentDetail
                if(cName.length > 25) {
                    cName = helperClass.adjustLongText(cName)
                }
                val rateAmount = if(c.Amount == 0.0) { "" }else{ dfa.format(c.Amount) }
                val chargeAmount = if(c.ChargeAmount < 1000.0){dfa.format(c.ChargeAmount)}else{
                    fourDecimalPlaces.decimalFormat(c.ChargeAmount)}
                //chargeAmount = chargeAmount.dropLast(2)
                var spaceChars = 20 - rateAmount.length - chargeAmount.length

                st+=c.ChargeAmount
                // compose padding chars interpolation for senior life line discount
                if(c.RateComponent.trim().uppercase() == ConstantData.SCD_COMPONENT) {
                    if(account.IsSenior) {
                        st -=account.SeniorDiscount
                        val strDiscount = "(${fourDecimalPlaces.decimalFormat(account.SeniorDiscount)})"
                        spaceChars = 20 - rateAmount.length - strDiscount.length
                    }
                }

                if(c.RateComponent.trim().uppercase() == ConstantData.LRD_COMPONENT) {
                    if(account.IsLifeLiner) {
                        st -=account.LifeLineDiscount
                        val strDiscount = "(${fourDecimalPlaces.decimalFormat(account.LifeLineDiscount)})"
                        spaceChars = 20 - rateAmount.length - strDiscount.length
                    }
                }

                var paddingSpaceChars = " "
                for (i in 0 until spaceChars) {
                    paddingSpaceChars = "$paddingSpaceChars "
                }

                var rightText2 = rateAmount + paddingSpaceChars + chargeAmount

                // compose string interpolation for senior life line discount
                if(c.RateComponent.trim().uppercase() == ConstantData.SCD_COMPONENT) {
                    if(account.IsSenior) {
                        rightText2 = rateAmount + paddingSpaceChars + "(${fourDecimalPlaces.decimalFormat(account.SeniorDiscount)})"
                    }
                }

                if(c.RateComponent.trim().uppercase() == ConstantData.LRD_COMPONENT) {
                    if(account.IsLifeLiner) {
                        rightText2 = rateAmount + paddingSpaceChars + "(${fourDecimalPlaces.decimalFormat(account.LifeLineDiscount)})"
                    }
                }

                p.printextWith(" $cName",rightText2, WoosimCmd.ALIGN_CENTER,2)
            }

            var subTotal = if(st < 1000.0){dfa.format(st)}else{
                fourDecimalPlaces.decimalFormat(st)}

            if(st < 0.0) {
                subTotal = "(${fourDecimalPlaces.decimalFormat(st).replace("-","")})"
            }

            if(components.isNotEmpty()){
                p.printextBoldWith("", "Sub Total $subTotal  ", WoosimCmd.ALIGN_CENTER,3,1)
            }
        }
    }
    //endregion

    open fun print2306And2307(
        data2306List: List<Data2306And7>,
        p: MobilePrinter
    ){

        if(data2306List.isNotEmpty()){
            p.printText("",WoosimCmd.ALIGN_LEFT)
            p.printText("",WoosimCmd.ALIGN_LEFT)
            p.printText("",WoosimCmd.ALIGN_LEFT)
            p.printTextWith("TAX INFORMATION",WoosimCmd.ALIGN_LEFT,2,1)
            p.printText("",WoosimCmd.ALIGN_LEFT)
            p.printText("",WoosimCmd.ALIGN_LEFT)
            val titleText = p.constructText30Space("Tax Code","Amount")
            p.printTextWith(titleText,WoosimCmd.ALIGN_LEFT,2,1)
        }

        for (data in data2306List) {
            val amount = "${data.amount}"
            val text = p.constructText30Space(data.taxCode,amount)
            p.printText(text,WoosimCmd.ALIGN_LEFT)
        }

        if(data2306List.isNotEmpty()){
            p.printText("",WoosimCmd.ALIGN_LEFT)
            p.printText("",WoosimCmd.ALIGN_LEFT)
        }
    }
}
