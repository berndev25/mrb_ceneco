package com.gte.meterreadingceneco.core.util

object EnumClass {
    enum class AccountEnumStatus {
        READ,
        UNREAD,
        PRINTED,
        UPLOADED,
        NOTFOUND,
        FOUND,
        STOPMETER,
        FORVERIFICATION,
        ERROR
    }
//FORVERIFICATION
    enum class POLICYCODE {
        scd,
        PLD
    }

    enum class ACCOUNTCLASSIFICATION_ABRV {
        HV,
        LV,
        R
    }

    enum class OMRREQUESTTYPE {
        RegM,
        NetM,
    }

    enum class PRINTER_TYPE {
        WOOSIM,
        DATAMAX
    }

    enum class RESPONSE_STATUS {
        SUCCESS,
        ERROR,
        RESET
    }
}