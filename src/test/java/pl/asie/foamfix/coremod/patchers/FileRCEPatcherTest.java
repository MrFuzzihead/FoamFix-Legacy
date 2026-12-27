package pl.asie.foamfix.coremod.patchers;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import pl.asie.foamfix.bugfixmod.coremod.BugfixModClassTransformer;

public class FileRCEPatcherTest {

    private BugfixModClassTransformer previousInstance;
    private Logger logger;

    @Before
    public void setUp() {
        previousInstance = BugfixModClassTransformer.instance;
        logger = mock(Logger.class);
        BugfixModClassTransformer transformer = mock(BugfixModClassTransformer.class);
        transformer.logger = logger;
        BugfixModClassTransformer.instance = transformer;
    }

    @After
    public void tearDown() {
        BugfixModClassTransformer.instance = previousInstance;
    }

    @Test
    public void stringConstructorCallIsWrappedWithSafeHelper() {
        byte[] input = fileUserBytes(
            "(Ljava/lang/String;Ljava/lang/String;)V",
            "(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;",
            new int[] { 0, 1 });
        FileRCEPatcher patcher = new FileRCEPatcher("BiblioRCEFix", "example/FileUser");

        byte[] output = patcher.patch("example.FileUser", input);

        assertFalse(java.util.Arrays.equals(input, output));
        List<MethodInsnNode> calls = methodCalls(output);
        assertTrue(
            hasCall(
                calls,
                "pl/asie/foamfix/ProxyCommon",
                "createFileSafe",
                "(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;"));
        assertFalse(hasCall(calls, "java/io/File", "<init>", "(Ljava/lang/String;Ljava/lang/String;)V"));
        verify(logger).info(contains("[BiblioRCEFix] Wrapping File constructor..."));
    }

    @Test
    public void fileParentConstructorCallIsWrappedWithSafeHelper() {
        byte[] input = fileUserBytes(
            "(Ljava/io/File;Ljava/lang/String;)V",
            "(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;",
            new int[] { 0, 1 });
        FileRCEPatcher patcher = new FileRCEPatcher("BiblioRCEFix", "example/FileUser");

        byte[] output = patcher.patch("example.FileUser", input);

        List<MethodInsnNode> calls = methodCalls(output);
        assertTrue(
            hasCall(
                calls,
                "pl/asie/foamfix/ProxyCommon",
                "createFileSafe",
                "(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;"));
        assertFalse(hasCall(calls, "java/io/File", "<init>", "(Ljava/io/File;Ljava/lang/String;)V"));
    }

    @Test
    public void unrelatedConstructorIsLeftUnchanged() {
        byte[] input = fileUserBytes("()V", "(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;", new int[0]);
        FileRCEPatcher patcher = new FileRCEPatcher("BiblioRCEFix", "example/FileUser");

        byte[] output = patcher.patch("example.FileUser", input);

        assertArrayEquals(input, output);
    }

    private static byte[] fileUserBytes(String fileCtorDesc, String methodDesc, int[] argLoads) {
        ClassNode node = new ClassNode();
        node.version = Opcodes.V1_6;
        node.access = Opcodes.ACC_PUBLIC;
        node.name = "example/FileUser";
        node.superName = "java/lang/Object";

        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "make", methodDesc, null, null);
        InsnList insns = method.instructions;
        insns.add(new TypeInsnNode(Opcodes.NEW, "java/io/File"));
        insns.add(new InsnNode(Opcodes.DUP));
        for (int arg : argLoads) {
            insns.add(new VarInsnNode(Opcodes.ALOAD, arg));
        }
        insns.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/io/File", "<init>", fileCtorDesc, false));
        insns.add(new InsnNode(Opcodes.ARETURN));
        node.methods.add(method);

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static List<MethodInsnNode> methodCalls(byte[] classBytes) {
        ClassNode node = new ClassNode();
        new ClassReader(classBytes).accept(node, 0);
        List<MethodInsnNode> calls = new ArrayList<MethodInsnNode>();
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn instanceof MethodInsnNode) calls.add((MethodInsnNode) insn);
            }
        }
        return calls;
    }

    private static boolean hasCall(List<MethodInsnNode> calls, String owner, String name, String desc) {
        for (MethodInsnNode call : calls) {
            if (owner.equals(call.owner) && name.equals(call.name) && desc.equals(call.desc)) return true;
        }
        return false;
    }
}
