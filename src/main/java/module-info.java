import mujica.reflect.modifier.CodeHistory;

@CodeHistory(date = "2023/12/12", name = "CDP")
module CRYCHIC {
    requires java.base;
    requires java.compiler;
    requires java.desktop;
    requires java.datatransfer;
    requires java.logging;
    requires java.management;

    requires annotations;
    requires org.slf4j;
    requires io.netty.all;

    exports mujica.reflect.modifier;
    exports mujica.reflect.function;
    exports mujica.reflect.basic;
    exports mujica.reflect.bytecode;
    exports mujica.reflect.source;
    exports mujica.io.function;
    exports mujica.io.stream;
    exports mujica.io.misc;
    exports mujica.io.hash;
    exports mujica.io.codec;
    exports mujica.io.compress;
    exports mujica.io.nest;
    exports mujica.io.fs;
    exports mujica.ds.common;
    exports mujica.ds.slot;
    exports mujica.ds.obj;
    exports mujica.ds.str;
    exports mujica.ds.any.list;
    exports mujica.ds.any.set;
    exports mujica.ds.any.heap;
    exports mujica.ds.bit;
    exports mujica.ds.bit.list;
    exports mujica.ds.i8;
    exports mujica.ds.i8.view;
    exports mujica.ds.i8.run;
    exports mujica.ds.i32;
    exports mujica.ds.i32.list;
    exports mujica.ds.i32.set;
    exports mujica.ds.i32.map;
    exports mujica.ds.i64;
    exports mujica.ds.f32;
    exports mujica.ds.f64;
    exports mujica.ds.sort;
    exports mujica.text.sequence;
    exports mujica.text.filter;
    exports mujica.text.sanitizer;
    exports mujica.text.collation;
    exports mujica.text.number;
    exports mujica.text.format;
    exports mujica.text.bnf;
    exports mujica.text.regex;
    exports mujica.algebra.discrete; // deprecated
    exports mujica.algebra.prime; // deprecated
    exports mujica.algebra.random; // deprecated
    exports mujica.geometry; // deprecated
    exports mujica.geometry.g2d; // deprecated
    exports mujica.json.container;
    exports mujica.json.handler;
    exports mujica.json.io;
    exports mujica.json.modifier;
    exports mujica.json.reflect;
    exports mujica.netty.concurrent;
    exports mujica.netty.mysql;
    exports mujica.netty.http;
    exports mujica.desktop;
    exports mujica.desktop.layout;

    uses java.util.spi.CalendarNameProvider;
    uses java.util.spi.LocaleNameProvider;

    provides java.nio.charset.spi.CharsetProvider with mujica.io.codec.TowboatCharsetProvider;
    provides java.nio.file.spi.FileTypeDetector with mujica.io.fs.ExtensionFileTypeDetector.Cached;

}
