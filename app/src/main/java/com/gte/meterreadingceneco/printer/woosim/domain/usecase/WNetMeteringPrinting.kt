package com.gte.meterreadingceneco.printer.woosim.domain.usecase

import android.content.Context
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.use_case.KwhUseUseCase
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import com.woosim.printer.WoosimCmd
import java.text.DecimalFormat
import javax.inject.Inject

class WNetMeteringPrinting : WoosimPrinting() {
    @Inject lateinit var kwhUsedUseCase: KwhUseUseCase

    //region PRINT READING
     fun printNetMeteringReading(
        context: Context,
        account: Account,
        routesViewModel: RoutesViewModel,
        kwh: Double,
        rateSegment: List<RateSegmentModel>,
        rateCharges: List<RatesChargeEntity>,
        exportReading: List<ExportRateComputation>,
        data2306List: List<Data2306And7>
    ) {
        val helperClass = HelperClass()
        val mobilePrinter = MobilePrinter.getInstance(context)
        mobilePrinter?.setMobilePrinter()
        mobilePrinter?.let {
                p ->

            printHeader(p, account, routesViewModel, kwh)
            p.printText("Net-Metering Customer - IMPORT BILL", WoosimCmd.ALIGN_LEFT)
            printHeaderReading(p, account)
            printRateComponent(rateSegment, rateCharges, p, account)
            p.printText("", WoosimCmd.ALIGN_LEFT)
            //if has arrears create layout later
            if(account.TotalArrearsAmount > 0.0){
                val powerBill = helperClass.decimalPlaces(account.PowerBillAmount,true)
                p.printextBoldWith("TOTAL CURRENT DUE", helperClass.decimalFormat(powerBill),
                    WoosimCmd.ALIGN_LEFT,2,1)

                var arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
                if(account.TotalArrearsAmount == 0.0) {
                    arrears = helperClass.decimalFormat(account.TotalArrearsAmount)
                }
                p.printextWith("Arrears",arrears, WoosimCmd.ALIGN_LEFT,2)
                p.printText("", WoosimCmd.ALIGN_LEFT)
            }

            val totalBill = helperClass.decimalPlaces(account.TotalBillAmount,true)
            p.printextBoldWith("Total Bill Amount", helperClass.decimalFormat(totalBill),
                WoosimCmd.ALIGN_LEFT,2,1)
            p.printText("", WoosimCmd.ALIGN_LEFT)

            printExportBreakdown(
                p = p,
                account = account,
                routesViewModel = routesViewModel,
                exportReading = exportReading,
                data2306List = data2306List
            )
        }
    }
    //endregion

    //region PRINT EXPORT
    private fun printExportBreakdown(
        p: MobilePrinter,
        account: Account,
        routesViewModel: RoutesViewModel,
        exportReading: List<ExportRateComputation>,
        data2306List: List<Data2306And7>
    ) {
        val helperClass = HelperClass()
        val fourDecimalPlaces = FourDecimalPlaces()
        val dateToday = DateToday()
        p.boldPrintTextFont2("EXPORT BILL", WoosimCmd.ALIGN_LEFT, 2)
        p.printText("------------------------------------------------", WoosimCmd.ALIGN_CENTER)
        p.printText("Date           Pres         Prev         KWH", WoosimCmd.ALIGN_CENTER)
        val dateRead = dateToday.splitDate(account.DateRead!!)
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
        p.printextWith(leftTextExport, rightTextExport, WoosimCmd.ALIGN_CENTER, 3)
        p.printText("------------------------------------------------", WoosimCmd.ALIGN_CENTER)
        p.printextWith("Customer Charge to DU", "", WoosimCmd.ALIGN_LEFT, 2)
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
                fourDecimalPlaces.decimalFormat(c.ChargeAmount)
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

            p.printextWith(" $cDetail", rightText, WoosimCmd.ALIGN_CENTER, 2)
        }
        //endregion

        //region MARK : PRINT EXPORT DEPOSIT NEXT TO RATE COMPONENT
        var exportDeposit = account.Extra4 ?: "0.0000"
        if (exportDeposit.isEmpty()) {
            exportDeposit = "0.0000"
        }

        val dblExportDeposit = exportDeposit.toDouble()
        if(dblExportDeposit > 0.00) {
            var exportDepositStr =
                fourDecimalPlaces.decimalFormat(exportDeposit.toDouble())
            if (exportDeposit.toDouble() > 0.0) {
                exportDepositStr =
                    fourDecimalPlaces.decimalFormat(exportDeposit.toDouble())
            }
            val spaceChars = 20 - "      ".length - exportDepositStr.length
            var paddingSpaceChars = " "
            for (i in 0 until spaceChars) {
                paddingSpaceChars = "$paddingSpaceChars "
            }

            val rightText = "      $paddingSpaceChars$exportDepositStr"
            p.printextWith(" Export Deposit", rightText, WoosimCmd.ALIGN_CENTER, 2)
            p.printText("", WoosimCmd.ALIGN_LEFT)
        }
        //endregion

        val amountExportDue = helperClass.decimalPlaces(account.AmountExportDue, true)
        val newFormatAmountExportDue = if (amountExportDue < 1000.0) {
            df.format(amountExportDue)
        } else {
            fourDecimalPlaces.decimalFormat(amountExportDue)
        }
        p.printextBoldWith(
            "TOTAL EXPORT AMOUNT",
            newFormatAmountExportDue,
            WoosimCmd.ALIGN_LEFT,
            2,
            1
        )

        if (account.ConsumerDeposit > 0.00) {
            val deposit = fourDecimalPlaces.decimalFormat(account.ConsumerDeposit)
            p.printText("Less: ", WoosimCmd.ALIGN_LEFT)
            p.printextWith("  ${ConstantData.ADVANCEPAYMENT}", deposit, WoosimCmd.ALIGN_LEFT, 2)
        }

        p.printText("", WoosimCmd.ALIGN_LEFT)
        val netExportAmount = if (account.NetBillAmount == 0.0) {
            helperClass.decimalFormat(account.NetBillAmount)
        } else {
            val netExport = helperClass.decimalPlaces(account.NetBillAmount, true)
            helperClass.decimalFormat(netExport)
        }
        p.printextBoldWith("TOTAL AMOUNT PAYABLE", netExportAmount, WoosimCmd.ALIGN_LEFT, 2, 2)
        print2306And2307(data2306List = data2306List,p)
        printBarWithAgentReceipt(p, account, routesViewModel, true)
        p.printBarCode(account.AccountID!!)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
        p.printText("\n", WoosimCmd.ALIGN_LEFT)
    }
    //endregion
}