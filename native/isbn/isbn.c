#include <jni.h>
#include <string.h>
#include <ctype.h>

static int is_valid_isbn10(const char *s) {
    int len = 0;
    char buf[20];
    for (int i = 0; s[i] != '\0'; i++) {
        if (s[i] != '-') {
            buf[len++] = s[i];
        }
    }
    buf[len] = '\0';

    if (len != 10) return 0;

    int sum = 0;
    for (int i = 0; i < 10; i++) {
        int value;
        if (i == 9 && (buf[i] == 'X' || buf[i] == 'x')) {
            value = 10;
        } else if (isdigit((unsigned char) buf[i])) {
            value = buf[i] - '0';
        } else {
            return 0;
        }
        sum += (10 - i) * value;
    }
    return (sum % 11) == 0;
}

static int is_valid_isbn13(const char *s) {
    int len = 0;
    char buf[20];
    for (int i = 0; s[i] != '\0'; i++) {
        if (s[i] != '-') {
            buf[len++] = s[i];
        }
    }
    buf[len] = '\0';

    if (len != 13) return 0;

    int sum = 0;
    for (int i = 0; i < 12; i++) {
        if (!isdigit((unsigned char) buf[i])) return 0;
        int digit = buf[i] - '0';
        sum += (i % 2 == 0) ? digit : digit * 3;
    }
    if (!isdigit((unsigned char) buf[12])) return 0;
    int check = buf[12] - '0';
    int calc = (10 - (sum % 10)) % 10;

    return check == calc;
}

JNIEXPORT jboolean JNICALL
Java_com_acme_lmp_nativebridge_IsbnNative_validateIsbn10(JNIEnv *env, jclass clazz, jstring isbn) {
    if (isbn == NULL) return JNI_FALSE;
    const char *chars = (*env)->GetStringUTFChars(env, isbn, 0);
    int result = is_valid_isbn10(chars);
    (*env)->ReleaseStringUTFChars(env, isbn, chars);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_acme_lmp_nativebridge_IsbnNative_validateIsbn13(JNIEnv *env, jclass clazz, jstring isbn) {
    if (isbn == NULL) return JNI_FALSE;
    const char *chars = (*env)->GetStringUTFChars(env, isbn, 0);
    int result = is_valid_isbn13(chars);
    (*env)->ReleaseStringUTFChars(env, isbn, chars);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_acme_lmp_nativebridge_IsbnNative_decodeEAN13(JNIEnv *env, jclass clazz, jstring ean) {
    if (ean == NULL) return NULL;
    const char *chars = (*env)->GetStringUTFChars(env, ean, 0);
    int ok = is_valid_isbn13(chars);
    jstring result = ok ? (*env)->NewStringUTF(env, chars) : NULL;
    (*env)->ReleaseStringUTFChars(env, ean, chars);
    return result;
}
