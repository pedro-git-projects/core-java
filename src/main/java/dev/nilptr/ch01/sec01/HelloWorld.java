package dev.nilptr.ch01.sec01;

public class HelloWorld {
    public static void main(String[] args) {
        // System is the class
        // out is a static field of type PrintStream
        // since it's a static field, it's instantiated by the JVM
        // and its lifetime is tied to the lifetime of System
        //
        // Coming from C, the mental model is clean: a class with only static fields and
        // methods is essentially a namespace with global variables and functions.
        // System is really just a namespace that groups JVM-level resources. new never
        // enters the picture.
        //
        // This pattern is actually common in Java, utility classes like
        // java.util.Math, java.util.Collections, etc. all follow the same pattern:
        // private constructor, only static members, never instantiated.
        System.out.println("Hello, world!");
    }
}

// When is a class loaded?
//
// A class is loaded lazily, on first active use. The JVM spec defines the
// triggers precisely, a class is initialized (which implies loading) when:
//
// An instance is created: new Foo()
// A static field is read or written: Foo.bar = 5
// A static method is called: Foo.doSomething()
// It's the main class of the program (main() entry point)
// A subclass is initialized (triggers loading of the parent)
