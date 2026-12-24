package com.github;

public class HelloWorld {

    // Declare a native C function
    private native void sayHello();

    // Load the C shared library
    static {
        System.loadLibrary("hello");
    }

    public static void main(String[] args) {

        System.out.println("Hello from Java!");

        HelloWorld obj = new HelloWorld();

        // Call the C function
        obj.sayHello();
    }
}