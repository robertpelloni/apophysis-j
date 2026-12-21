package org.apophysis;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.ScriptableObject;

/**
 * Rhino edge coverage for the scripting bridge ({@code TODO.md} immediate
 * item): {@link JSTransform#getValue} type coercion plus the
 * java2js/js2java round-trip through a real Rhino {@link Context}, without
 * instantiating any UI.
 */
public class JSTransformTest {

    @Test
    public void testGetValueNumericTypes() {
        JSTransform t = new JSTransform(null);

        assertEquals(2.5, t.getValue(Double.valueOf(2.5)), 0.0);
        assertEquals(3.0, t.getValue(Integer.valueOf(3)), 0.0);
        assertEquals(4.0, t.getValue(Long.valueOf(4L)), 0.0);
        assertEquals(1.5, t.getValue(Float.valueOf(1.5f)), 0.0001);
    }

    @Test
    public void testGetValueNonNumericYieldsZero() {
        JSTransform t = new JSTransform(null);

        // Anything that is not a boxed number silently becomes 0:
        // strings from user scripts, null, and JS undefined alike.
        assertEquals(0.0, t.getValue("abc"), 0.0);
        assertEquals(0.0, t.getValue(null), 0.0);
        assertEquals(0.0, t.getValue(Context.getUndefinedValue()), 0.0);
    }

    @Test
    public void testInitRequiresEnteredContext() {
        JSTransform t = new JSTransform(null);
        // No Context.enter() on this thread on purpose: init() dereferences
        // Context.getCurrentContext(), so scripting callers must enter a
        // Rhino context first.
        try {
            t.init();
            fail("init() outside Context.enter() must fail fast");
        } catch (NullPointerException expected) {
        }
    }

    @Test
    public void testJava2JsExposesCoefficients() {
        ControlPoint cp = new ControlPoint();
        cp.xform[0].c00 = 1.0;
        cp.xform[0].c01 = 0.25;
        cp.xform[0].c10 = -0.5;
        cp.xform[0].c11 = 0.75;
        cp.xform[0].c20 = 0.1;
        cp.xform[0].c21 = -0.2;

        Context cx = Context.enter();
        try {
            JSTransform t = new JSTransform(null);
            t.java2js(cp, 0);

            // java2js negates the off-diagonal B/C terms (see js2java).
            assertEquals(1.0, t.getValue(ScriptableObject.getProperty(t, "A")), 0.0);
            assertEquals(-0.25, t.getValue(ScriptableObject.getProperty(t, "B")), 0.0);
            assertEquals(0.5, t.getValue(ScriptableObject.getProperty(t, "C")), 0.0);
            assertEquals(0.75, t.getValue(ScriptableObject.getProperty(t, "D")), 0.0);
            assertEquals(0.1, t.getValue(ScriptableObject.getProperty(t, "E")), 0.0);
            assertEquals(-0.2, t.getValue(ScriptableObject.getProperty(t, "F")), 0.0);
        } finally {
            Context.exit();
        }
    }

    @Test
    public void testRhinoScriptRoundTrip() {
        ControlPoint cp = new ControlPoint();

        Context cx = Context.enter();
        try {
            JSTransform t = new JSTransform(null);
            t.java2js(cp, 0);

            // The transform itself is the JS scope: a user script assigning
            // to A/Weight must flow back into the xform via js2java.
            cx.evaluateString(t, "A = 2.5; Weight = 0.75;", "test", 1, null);

            ControlPoint out = new ControlPoint();
            t.js2java(out, 0);

            assertEquals(2.5, out.xform[0].c00, 0.0);
            assertEquals(0.75, out.xform[0].density, 0.0);
        } finally {
            Context.exit();
        }
    }

    @Test
    public void testRhinoStringAssignmentYieldsZero() {
        ControlPoint cp = new ControlPoint();

        Context cx = Context.enter();
        try {
            JSTransform t = new JSTransform(null);
            t.java2js(cp, 0);

            // Documents the silent-zero edge: a script assigning a
            // non-number wipes the coefficient to 0 instead of failing.
            cx.evaluateString(t, "A = 'oops';", "test", 1, null);

            ControlPoint out = new ControlPoint();
            t.js2java(out, 0);

            assertEquals(0.0, out.xform[0].c00, 0.0);
        } finally {
            Context.exit();
        }
    }

    @Test
    public void testClonePreservesValues() {
        ControlPoint cp = new ControlPoint();
        cp.xform[0].c00 = 2.0;
        cp.xform[0].density = 0.5;

        Context cx = Context.enter();
        try {
            JSTransform t = new JSTransform(null);
            t.java2js(cp, 0);

            JSTransform copy = t.Clone();

            assertEquals(t.A, copy.A, 0.0);
            assertEquals(t.Weight, copy.Weight, 0.0);
            assertEquals(2.0, copy.A, 0.0);
            assertArrayEquals(t.Variation, copy.Variation, 0.0);
        } finally {
            Context.exit();
        }
    }
}
