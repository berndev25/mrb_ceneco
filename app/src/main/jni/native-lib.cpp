//
// Created by Bernz on 18/11/2021.
//

#include <jni.h>
#include "native-lib.h"

#include <string>

extern "C" jstring
Java_com_gte_meterreadingceneco_core_util_NativePref_getNative1(JNIEnv *env, jobject thiz) {
    std::string secretkey = "CENPreference";
    return env->NewStringUTF(secretkey.c_str());
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_gte_meterreadingceneco_core_util_NativePref_getNative3(JNIEnv *env, jobject thiz) {
    std::string LOGIN_API = "df67572fc20ed5b9bc2e3cfe34bdec3e";
    return env->NewStringUTF(LOGIN_API.c_str());
}

/**
 * STAGING
 * */
extern "C"
JNIEXPORT jstring JNICALL
Java_com_gte_meterreadingceneco_core_util_NativePref_getNative2(JNIEnv *env, jobject thiz) {
    std::string HOST_NAME = "http://gateway-api.wegotexperts.com";
    return env->NewStringUTF(HOST_NAME.c_str());
}


/**
 * PRODUCTION
 *
 * */
extern "C"
JNIEXPORT jstring JNICALL
Java_com_gte_meterreadingceneco_core_util_NativePref_getNative5(JNIEnv *env, jobject thiz) {
    std::string HOST_NAME = "http://192.168.7.198";
    return env->NewStringUTF(HOST_NAME.c_str());
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_gte_meterreadingceneco_core_util_NativePref_getNative4(JNIEnv *env, jobject thiz) {
    std::string FILE_DOMAIN = "http://192.168.7.233";
    return env->NewStringUTF(FILE_DOMAIN.c_str());
}