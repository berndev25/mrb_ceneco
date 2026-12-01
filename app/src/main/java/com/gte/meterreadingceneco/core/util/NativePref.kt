package com.gte.meterreadingceneco.core.util

class NativePref {

    external fun getNative1():String
    external fun getNative2():String
    external fun getNative3():String
    external fun getNative4():String
    external fun getNative5():String
//    external fun getNative6():String
//    external fun getNative7():String
//    external fun getNative8():String
//    external fun getNative9():String
//    external fun getNative10():String
//    external fun getNative11():String
//    external fun getNative12():String
//    external fun getNative13():String
//    external fun getNative14():String
//    external fun getNative15():String
//    external fun getNative16():String
//    external fun getNative17():String
//    external fun getNative18():String
//    external fun getNative19():String
//    external fun getNative20():String
//    external fun getNative21():String
    companion object {
        init {
            System.loadLibrary("native-lib")
        }
    }
}