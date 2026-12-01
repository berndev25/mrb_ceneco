package com.gte.meterreadingceneco.generate_bill_and_printing.data.repository

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.INetMeteringReading
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.use_cases.RateComponentChargeUseCase
import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.repositories.*
import com.gte.meterreadingceneco.main_feature.domain.use_case.*
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.data_model.GenerationBillState
import com.gte.meterreadingceneco.main_feature.presentation.data_model.LifeLineModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.SeniorPolicy
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Town
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel

import com.gte.meterreadingceneco.printer.datamax.domain.usecases.DatamaxPrinter
import com.gte.meterreadingceneco.printer.datamax.domain.usecases.NetMeteringPrint
import com.gte.meterreadingceneco.printer.woosim.domain.usecase.MobilePrinter
import com.gte.meterreadingceneco.printer.woosim.domain.usecase.WNetMeteringPrinting
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject



class NetMeteringImpl @Inject constructor(
    private val seniorPolicyRepository: ISeniorPolicyRepository,
    private val lifeLineRepository: ILifeLinePolicyRepository,
    private val rateScheduleRepository: IRateScheduleRepository,
    private val townRepository:ITownRepository,
    private val accountRepository: IAccountsRepository,
    private val rateSegmentRepository: IRateSegmentRepository,
    private val exportComputationRepository: IExportComputationRepository,
    private val componentChargeUseCase: RateComponentChargeUseCase,
    private val kwhUsedUseCase: KwhUseUseCase,
    private val datamax: NetMeteringPrint

): INetMeteringReading {

    //region GENERATE READING
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun generateReading(
        rateChargeUseCase: RateChargesUseCase,
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?,
        kwh: Double
    ): Flow<GenerationResult<GenerationBillState>> = flow {
        //emit(GenerationResult.Loading())
        val town: Town? = townRepository.getTowns(account.TownCode!!).firstOrNull()
        var totalSeniorDiscount= 0.00
        var totalLifeLineDiscount = 0.00
        var isLifeLiner = false
        var isSenior = false
        var lifeLineDiscountPercent = 0.00
        var scDiscountPercent = 0.00
        var totalOURDiscount = 0.00

        if (account.ReadingStatus != EnumClass.AccountEnumStatus.UNREAD.toString()) {
            //meaning edit reading
            rateChargeUseCase.deleteRateCharges(account.AccountID!!)
            exportComputationRepository.deleteExportComputation(account.AccountID!!)
        }

        val scPolicy: SeniorPolicy? =
            seniorPolicyRepository.getPolicyAccClass(account.AccountClassification!!.trim()).firstOrNull {
                it.PolicyCode.trim().lowercase() == EnumClass.POLICYCODE.scd.toString().trim()
                    .lowercase()
            }

        //CHECK ACCOUNT IS LIFELINER
        account.Notes3?.let { l ->
            if(l == "1") {
                val lifeLifePolicy: LifeLineModel? =
                    lifeLineRepository.getLifeLinePolicy(account.AccountClassification!!.trim(),kwh)

                lifeLifePolicy?.let {
                    isLifeLiner = true
                    lifeLineDiscountPercent= it.LifeLineInDecimal
                }
            }
        }

        delay(2000L)


        if(account.IsSCDiscount) {
            scPolicy?.let {
                if (kwh >= it.MinkWh && kwh <= it.MaxkWh) {
                    isSenior = true
                    scDiscountPercent = it.PercentAmount
                }
            }
        }

        val rateSchedules = rateScheduleRepository.getRateSchedule(
            rateCode = "%${account.Extra1!!}%",
            accountClassification = "%${account.AccountClassification!!}%"
        )

        if(rateSchedules.isEmpty()) {
            emit(
                GenerationResult.Error(
                    data = GenerationBillState(
                        account = account,
                        message = ConstantData.MESSAGE_NO_RATE_SCHEDULE,
                        isBillPrinting = false
                    )
                )
            )
        }else{
            var powerBill = 0.0
            val fourDecimalPlaces = FourDecimalPlaces()
            val ratesChargeList: ArrayList<RatesChargeEntity> = arrayListOf()

            val rateSchedNotPerSegment = rateSchedules.filter {
                it.RateSchedType != ConstantData.PERSEGMENT && !it.IsExport
            }

            //COMPUTE RATES NOT PER SEGMET
            for (rate in rateSchedNotPerSegment) {
                var rateCharge = componentChargeUseCase.getComponentCharge(rate = rate, account = account, false)

                if(isSenior) {
                    if (rate.IsDiscount && rate.RateComponent != ConstantData.SCS_COMPONENT) {
                        totalSeniorDiscount += rateCharge
                    }

                    if (rate.RateComponent == ConstantData.SCS_COMPONENT) {
                        rateCharge = 0.000
                    }
                }

                if(isLifeLiner){
                    if (rate.IsDiscount && rate.RateComponent != ConstantData.LRS_COMPONENT) {
                        totalLifeLineDiscount += rateCharge
                    }

                    if (rate.RateComponent == ConstantData.LRS_COMPONENT) {
                        rateCharge = 0.000
                    }
                }

                if (account.IsOverUnderRecovery) {
                    if (rate.IsOverUnder) {
                        totalOURDiscount += rate.Amount
                        rateCharge = 0.000
                    }
                }//2200000181

                //COMPUTE LOCAL TAX
                if (rate.RateSchedType.trim().uppercase() == ConstantData.LOCALTAX) {
                    val localTax = town?.let {
                        fourDecimalPlaces.decimalPlaces(it.Extra1.toDouble(), false)
                    } ?: 0.0
                    val kwhUsed = kwhUsedUseCase.getKwhUsed(account,false)
                    rateCharge = localTax * kwhUsed
                        //fourDecimalPlaces.decimalPlaces(localTax * kwhUsed,false)
                }

                //COMPUTE BUSINESS TAX
                if (rate.RateSchedType.trim().uppercase() == ConstantData.BUISNESSTAX) {
                    val businessTax = town?.let {
                        fourDecimalPlaces.decimalPlaces(it.Extra2.toDouble(), false)
                    } ?: 0.0
                    val kwhUsed = kwhUsedUseCase.getKwhUsed(account,false)
                    rateCharge = businessTax * kwhUsed
                        //fourDecimalPlaces.decimalPlaces(businessTax * kwhUsed,false)
                }

                powerBill += rateCharge
                val rateChargeData = RatesChargeEntity(
                    0,
                    account.AccountID!!,
                    rate.RateSegmentCode,
                    rate.RateComponent,
                    rate.PrintOrder,
                    rate.Amount,
                    rate.RateComponentDetails,
                    rateCharge
                )

                rateChargeUseCase.insertCharges(rateChargeData)
                ratesChargeList.add(rateChargeData)
            }

            //GENERATION FOR PER SEGMENT
            val listPerSegment = rateSchedules.filter {
                it.RateSchedType.trim().uppercase() == ConstantData.PERSEGMENT && !it.IsExport
            }

            for (perSegment in listPerSegment){
                val mSegmentList = ratesChargeList.filter {
                    perSegment.Extra1.trim().toInt() == it.RateSegmentCode
                }

                val subTotal = mSegmentList.sumOf {
                    it.ChargeAmount
                }

                val rateCharge = subTotal * perSegment.Amount
                    //fourDecimalPlaces.decimalPlaces(subTotal * perSegment.Amount,false)
                powerBill += rateCharge
                val rateChargeData = RatesChargeEntity(
                    0,
                    account.AccountID!!,
                    perSegment.RateSegmentCode,
                    perSegment.RateComponent,
                    perSegment.PrintOrder,
                    perSegment.Amount,
                    perSegment.RateComponentDetails,
                    rateCharge
                )

                rateChargeUseCase.insertCharges(rateChargeData)
                ratesChargeList.add(rateChargeData)
            }


            if (isSenior) {
                val discount = totalSeniorDiscount * scDiscountPercent
                    //fourDecimalPlaces.decimalPlaces(totalSeniorDiscount * scDiscountPercent, false)
                powerBill -= discount
                account.SeniorDiscount = discount
            }

            if (isLifeLiner) {

                val discount = totalLifeLineDiscount * lifeLineDiscountPercent
//                    fourDecimalPlaces.decimalPlaces(
//                    totalLifeLineDiscount * lifeLineDiscountPercent,
//                    false
//                )
                powerBill -= discount
                account.LifeLineDiscount = discount
            }

            account.IsSenior = isSenior
            account.IsLifeLiner = isLifeLiner

            DateToday().getDate()?.let {
                account.DateRead = it
                val dueDate = DateClass().createDueDate(it)
                account.DueDate = dueDate
            }
            account.PowerBillAmount = powerBill
                //fourDecimalPlaces.decimalPlaces(powerBill,false)
            //add arrears if available
            var totalBillAmount = powerBill + account.TotalArrearsAmount
            //minus the consumer deposit
            totalBillAmount -= account.ConsumerDeposit

            account.TotalBillAmount = totalBillAmount
                //fourDecimalPlaces.decimalPlaces(totalBillAmount,false)
            if (remarksData == null) {
                account.ReadingStatus = EnumClass.AccountEnumStatus.READ.toString()
            } else {
                account.ReadingStatus = EnumClass.AccountEnumStatus.FORVERIFICATION.toString()
            }

            //region COMPUTE FOR EXPORT BILL
            val exportComponents = rateScheduleRepository.rateComponentSubjectToExport(
                rateCode = account.Extra1!!,
                accountClassification = account.AccountClassification!!
            )

            var exportDueBill = 0.0
            for (rate in exportComponents) {
                val rateCharge = componentChargeUseCase.getComponentCharge(rate, account, true)
                //helper.getCharges(rate, account, true)
                val numberSign = 1 //positive
                if (rate.IsExport) {
                    exportDueBill += rateCharge
                }

                val exportBreakdown = ExportRateComputation(
                    0,
                    account.AccountID!!,
                    rate.RateSegmentCode,
                    rate.RateComponent,
                    rate.PrintOrder,
                    rate.Amount,
                    numberSign,
                    rateCharge,
                    rate.RateComponentDetails
                )

                exportComputationRepository.insertExportComputation(exportBreakdown)
            }
            var exportDeposit = account.Extra4 ?: "0.00"
            if (exportDeposit.isEmpty()) {
                exportDeposit = "0.00"
            }
            exportDueBill += exportDeposit.toDouble()
            var netExportBill: Double =
                account.TotalBillAmount - (exportDueBill + account.ConsumerDeposit)

            if (netExportBill < 0) {
                netExportBill = 0.00
                // if negative result, the amount will be added to export deposit
                // backend process
            }

            account.AmountExportDue = exportDueBill
                //fourDecimalPlaces.decimalPlaces(exportDueBill, false)
            account.NetBillAmount = netExportBill
                //fourDecimalPlaces.decimalPlaces(netExportBill, false)
            //endregion

            accountRepository.updateAccount(account.toAccountEntity())

            emit(
                GenerationResult.Success(
                    data = GenerationBillState(
                        account = account,
                        message = "success",
                        isBillPrinting = remarksData?.HasBillPrinting ?: true
                    )
                )
            )
        }
    }
    //endregion

    //region PRINT READING
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun printReading(
        rateCharges: List<RatesChargeEntity>,
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?,
        kwh: Double,
        context: Context,
        printerName: String,
        data2306List: List<Data2306And7>
    ): Flow<GenerationResult<GenerationBillState>> = flow {
        val rateSegment = rateSegmentRepository.getSegment()

        val exportReading = exportComputationRepository.getExportComponentComputation(account.AccountID!!)

        if (printerName == EnumClass.PRINTER_TYPE.DATAMAX.toString()){
            //region DATAMAX INSTANCE
            val datamaxPrinter = DatamaxPrinter.getInstance(context)
            val isSuccess = datamaxPrinter.blueToothConnect()
            if (isSuccess) {
                datamax.printNetMeteringReading(
                    account = account,
                    routesViewModel = routesViewModel,
                    rateSegment = rateSegment,
                    kwh = kwh,
                    rateCharges = rateCharges,
                    datamax = datamaxPrinter,
                    exportReading = exportReading,
                    data2306List = data2306List
                )

                accountRepository.updateStatus(
                    EnumClass.AccountEnumStatus.PRINTED.toString(),
                    0,
                    pID = account.pID
                )
                emit(
                    GenerationResult.Success(
                        data = GenerationBillState(
                            account = account,
                            message = "success",
                            isBillPrinting = remarksData?.HasBillPrinting ?: true
                        )
                    )
                )
            } else {
                emit(
                    GenerationResult.Success(
                        data = GenerationBillState(
                            account = account,
                            message = "Please connect your printer",
                            isBillPrinting = false
                        )
                    )
                )
            }
            //endregion
        }
        else if (printerName == EnumClass.PRINTER_TYPE.WOOSIM.toString()){
            //region WOOSIM INSTANCE
            val mobilePrinter = MobilePrinter.getInstance(context)
            mobilePrinter?.setMobilePrinter()
            mobilePrinter?.let {
                val woosim = WNetMeteringPrinting()

                try {
                    woosim.printNetMeteringReading(
                        context = context,
                        account = account,
                        routesViewModel = routesViewModel,
                        kwh = kwh,
                        rateSegment = rateSegment,
                        rateCharges = rateCharges,
                        exportReading = exportReading,
                        data2306List = data2306List
                    )

                    accountRepository.updateStatus(
                        EnumClass.AccountEnumStatus.PRINTED.toString(),
                        0,
                        pID = account.pID
                    )
                    emit(
                        GenerationResult.Success(
                            data = GenerationBillState(
                                account = account,
                                message = "success",
                                isBillPrinting = remarksData?.HasBillPrinting ?: true
                            )
                        )
                    )
                }catch (e:UninitializedPropertyAccessException){
                    emit(
                        GenerationResult.Success(
                            data = GenerationBillState(
                                account = account,
                                message = "Something went wrong printer connection.",
                                isBillPrinting = false
                            )
                        )
                    )
                }
            }

            if(mobilePrinter == null) {
                emit(
                    GenerationResult.Success(
                        data = GenerationBillState(
                            account = account,
                            message = "Cannot print using woosim, please check your connection to woosim.",
                            isBillPrinting = false
                        )
                    )
                )
            }
            //endregion
        }
    }
    //endregion
}