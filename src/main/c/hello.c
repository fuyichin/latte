#include <jni.h>
#include <stdio.h>

int plus1(int n);

JNIEXPORT void JNICALL
Java_com_github_latte_HelloWorld_sayHello(
    JNIEnv *env,
    jobject thisObj)
{
    printf("Hello from C!\n");
}

JNIEXPORT jint JNICALL Java_com_github_latte_HelloWorld_plus1
  (JNIEnv *env, jobject obj, jint n) {
    return (jint)plus1(n);
}

int plus1(int n) {
    return n+1;
}