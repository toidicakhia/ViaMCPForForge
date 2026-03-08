/*
 * ViaMCPForForge
 * A mod that it helps you play on any version to 1.21.11.
 * Copyright 2024-2026 by toidicakhia
 */
package me.toidicakhia.viamcpforforge.utils;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/**
 * A bytecode class reader and writer util
 *
 * @author CCBlueX
 */
public class ASMUtils {

    public static ClassNode toClassNode(byte[] bytes) {
        ClassReader classReader = new ClassReader(bytes);
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, 0);
        return classNode;
    }

    public static byte[] toBytes(ClassNode classNode) {
        ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classNode.accept(classWriter);
        return classWriter.toByteArray();
    }
}
