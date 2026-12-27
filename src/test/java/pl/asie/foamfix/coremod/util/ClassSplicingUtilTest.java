package pl.asie.foamfix.coremod.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

import pl.asie.foamfix.bugfixmod.coremod.BugfixModClassTransformer;

public class ClassSplicingUtilTest {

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
    public void spliceAddsMissingMethodWhenAllowed() {
        ClassNode target = newClass("example/Target");
        byte[] sourceBytes = toBytes(newClassWithMethod("example/Source", "added"));

        boolean changed = ClassSplicingUtil.spliceClasses(target, sourceBytes, "example.Source", true, "added");

        assertTrue(changed);
        assertNotNull(findMethod(target, "added", "()V"));
        verify(logger).info(contains("Added METHOD: example.Target.added"));
    }

    @Test
    public void spliceSkipsMissingMethodWhenNotAllowed() {
        ClassNode target = newClass("example/Target");
        byte[] sourceBytes = toBytes(newClassWithMethod("example/Source", "added"));

        boolean changed = ClassSplicingUtil.spliceClasses(target, sourceBytes, "example.Source", false, "added");

        assertFalse(changed);
        assertEquals(0, target.methods.size());
    }

    @Test
    public void spliceReplacesExistingMethodAndKeepsBackup() {
        ClassNode target = newClass("example/Target");
        target.methods.add(newMethod("foo"));
        byte[] sourceBytes = toBytes(newClassWithMethod("example/Source", "foo"));

        boolean changed = ClassSplicingUtil.spliceClasses(target, sourceBytes, "example.Source", false, "foo");

        assertTrue(changed);
        assertNotNull(findMethod(target, "foo", "()V"));
        assertNotNull(findMethod(target, "foo_foamfix_old", "()V"));
        verify(logger).info(contains("Spliced in METHOD: example.Target.foo"));
    }

    @Test
    public void spliceAddsFieldAndFoamFixInterface() {
        ClassNode target = newClass("example/Target");
        ClassNode source = newClassWithMethod("example/Source", "unused");
        source.interfaces.add("pl/asie/foamfix/IFoamFix");
        source.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "bar", "I", null, null));

        boolean changed = ClassSplicingUtil.spliceClasses(target, toBytes(source), "example.Source", true, "bar");

        assertTrue(changed);
        assertEquals(1, target.interfaces.size());
        assertEquals("pl/asie/foamfix/IFoamFix", target.interfaces.get(0));
        assertEquals(1, target.fields.size());
        assertEquals("bar", target.fields.get(0).name);
        verify(logger).info(contains("Added FIELD: example.Target.bar"));
    }

    @Test
    public void replaceClassesRemapsSourceClassToTarget() {
        ClassNode target = newClass("example/Target");
        byte[] sourceBytes = toBytes(newClassWithMethod("example/Source", "foo"));

        ClassNode result = ClassSplicingUtil.replaceClasses(target, sourceBytes, "example.Source");

        assertEquals("example/Target", result.name);
        assertNotNull(findMethod(result, "foo", "()V"));
        verify(logger).info(contains("Replacing example/Target with example.Source"));
    }

    @Test
    public void nullSpliceBytesThrowRuntimeException() {
        ClassNode target = newClass("example/Target");

        try {
            ClassSplicingUtil.spliceClasses(target, (byte[]) null, "example.Missing", true, "foo");
            throw new AssertionError("expected RuntimeException");
        } catch (RuntimeException expected) {
            assertEquals("Class example.Missing not found! This is a FoamFix bug!", expected.getMessage());
        }
    }

    @Test
    public void nullReplaceBytesThrowRuntimeException() {
        ClassNode target = newClass("example/Target");

        try {
            ClassSplicingUtil.replaceClasses(target, (byte[]) null, "example.Missing");
            throw new AssertionError("expected RuntimeException");
        } catch (RuntimeException expected) {
            assertEquals("Class example.Missing not found! This is a FoamFix bug!", expected.getMessage());
        }
    }

    private static ClassNode newClass(String name) {
        ClassNode node = new ClassNode();
        node.version = Opcodes.V1_6;
        node.access = Opcodes.ACC_PUBLIC;
        node.name = name;
        node.superName = "java/lang/Object";
        return node;
    }

    private static ClassNode newClassWithMethod(String name, String methodName) {
        ClassNode node = newClass(name);
        node.methods.add(newMethod(methodName));
        return node;
    }

    private static MethodNode newMethod(String name) {
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, name, "()V", null, null);
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        return method;
    }

    private static MethodNode findMethod(ClassNode node, String name, String desc) {
        for (MethodNode method : node.methods) {
            if (name.equals(method.name) && desc.equals(method.desc)) return method;
        }
        return null;
    }

    private static byte[] toBytes(ClassNode node) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
