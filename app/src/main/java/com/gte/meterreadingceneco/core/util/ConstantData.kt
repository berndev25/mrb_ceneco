@file:Suppress("PropertyName")

package com.gte.meterreadingceneco.core.util

class ConstantData {

    companion object {
        // Message types sent from the BluetoothPrintService Handler
        const val MESSAGE_DEVICE_NAME = 1
        const val MESSAGE_TOAST = 2
        const val MESSAGE_READ = 3

        // Key names received from the BluetoothPrintService Handler
        const val DEVICE_ID = "device_id"
        const val DEVICE_NAME = "device_name"
        const val TOAST = "toast"

        const val DATE_PATTERN_1 = "yyyy-MM-dd'T'HH:mm:ss"
        const val DATE_PATTERN_2 = "MM/dd/yyyy HH:mm:ss a"
        const val DATE_PATTERN_3 = "MMM d, yyyy"
        const val DATE_PATTERN_4 = "yyyy-MM-dd HH:mm:ss"
        //"2022-12-17"
        const val DATE_PATTERN_5 = "yyyy-MM-dd"


        const val SCAN_RESULT = "SCAN_RESULT"
        const val ISLOGIN = "islogin"
        const val ALLOW_AVERAGING = "allow_av"
        const val ALLOW_AUTO_SYNC = "allow_sync"

        //response code
        const val UNAUTHORIZE_CODE = "401"
        const val INTERNAL_ERROR_CODE = "500"
        const val API_EXCEPTION_ERROR_CODE = "501"
        const val SUCESS_CODE = "200"
        const val NO_RATE_SCHEDULE_CODE = "300"
        const val NO_CONNECTION_ERROR_CODE = "404"
        const val API_SUCCESS_CODE = 0
        const val RESPONSE_SUCCESS_MESSAGE = "Success"
        const val RESPONSE_ERROR_MESSAGE = "Error response"
        const val IN_PROCESS = "processing"
        const val IS_DONE = "Done"

        const val TIMEOUT_MILLIS = 5000

        const val DOWNLOAD_ROUTE_CLAZZ = "drc"
        const val DOWNLOAD_ACCOUNTS_CLAZZ = "dac"
        const val DOWNLOAD_RATES_CLAZZ = "drsc"
        const val DOWNLOAD_POLICY_CLAZZ = "dpc"
        const val DOWNLOAD_AVERAGING_CLAZZ = "davc"
        const val DOWNLOAD_LIFELINE_POLICY_CLAZZ = "dllpc"
        const val DOWNLOAD_ARREARS_CLAZZ = "dars"
        const val DOWNLOAD_TOWN_CLAZZ = "dtc"
        const val UPDATE_DOWNLOAD_CLAZZ = "udc"
        const val UPLOAD_READING_CLAZZ = "urc"
        const val LOGIN_CLAZZ = "lc"
        const val READER_CLAZZ = "rc"
        const val DOWNLOAD_EXPORT_DEPOSIT = "ded"
        const val DOWNLOAD_OMR_TYPE_CLAZZ = "dotc"
        const val DOWNLOAD_SEGMENT_CLAZZ = "dsc"
        const val DOWNLOAD_REMARKS_CLAZZ = "drmrksc"

        const val PERKMO = "PERKMO"
        const val PERMO = "PERMO"
        const val PERKWH = "PERKWH"
        const val PERKWHDASHPrevMo = "PERKWH-PrevMo"
        const val PERKWHPrevMo = "PERKWHPrevMo"
        const val PERKWHPriorMo = "PERKWHPriorMo"
        const val PERKW = "PERKW"
        const val PERSEGMENT = "PERSEGMENT"
        const val BUISNESSTAX = "BUISNESSTAX"
        const val LOCALTAX = "LOCALTAX"

        const val NOT_FOUND_REMARKS = "Not Found Meter"

        const val LONGITUDE = "longitude"
        const val LATITUDE = "latitude"
        const val CLIENT_NAME = "client_name"
        const val CLIENT_ADDRESS = "client_add"

        const val COMPLETE_DOWNLOAD = "complete_download"
        const val SCS_COMPONENT = "SCS"
        const val LRS_COMPONENT = "LRS"
        const val LRD_COMPONENT = "LRD"
        const val SCD_COMPONENT = "SCD"

        const val CONTAIN_PREVIOUS_MONTH_COMPONENT = "(PREVIOUS MONTH)"

        const val LOWER_VOLTAGE = "LOWER VOLTAGE"
        const val HIGHER_VOLTAGE ="HIGHER VOLTAGE"
        const val RESEDENTIAL ="RESIDENTIAL"

        const val STOP_METER_AVERAGING = "Stop Meter(Averaging)"
        const val BELOW_PREVIOUS_READING = "Below Previous Reading"

        const val UPLOAD_COMPLETE = "Upload Complete"
        const val CENECO_TITLE = "Central Negros Electric Coop. Inc."
        const val CENECO_ADDRES = "Cor. Mabini-Gonzaga St., Bacolod City 6100"
        const val CENECO_NUMBER = "458-6777 local 1101, 1101,1103"
        const val SOA = "STATEMENT OF ACCOUNT"
        const val ADVANCEPAYMENT = "Advance Payment"

        const val PRINTER_TYPE_INTENT = "printer_type"
        const val MISSING_INVALID_TOKEN = "Missing/Invalid token."

        const val UPLOAD_FOUND_REQUEST_TAG = "ufrt"
        const val UPLOAD_READING_REQUEST_TAG = "urrt"
        const val UPLOAD_NOT_FOUND_READING_REQUEST_TAG = "unfrrt"
        const val MESSAGE_NO_RATE_SCHEDULE = "Cannot generate bill, please contact administrator."
        const val PESOS_SIGN = "₱"
        const val PHOTO_FILE_NAME_EXTRAS = "pfne"
    }
}


//http://dev.teslasuite.com:8080/noreco_api/billing_api.asp?cmd=getRoutes&mac=00:fd:20:44:bb:55