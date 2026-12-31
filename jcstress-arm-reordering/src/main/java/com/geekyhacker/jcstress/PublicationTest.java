package com.geekyhacker.jcstress;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.IIII_Result;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

/**
 * One thread publishes an object, another one reads it.
 * A result of -1 means the reference was not visible yet.
 */
public class PublicationTest {

    public static class Payload {
        int x1, x2, x3, x4;

        Payload(int v) {
            x1 = v;
            x2 = x1 + v;
            x3 = x2 + v;
            x4 = x3 + v;
        }
    }

    public static class FinalPayload {
        final int x1, x2, x3, x4;

        FinalPayload(int v) {
            x1 = v;
            x2 = x1 + v;
            x3 = x2 + v;
            x4 = x3 + v;
        }
    }

    static void read(Payload p, IIII_Result r) {
        if (p == null) {
            r.r1 = r.r2 = r.r3 = r.r4 = -1;
        } else {
            r.r1 = p.x1;
            r.r2 = p.x2;
            r.r3 = p.x3;
            r.r4 = p.x4;
        }
    }

    static void read(FinalPayload p, IIII_Result r) {
        if (p == null) {
            r.r1 = r.r2 = r.r3 = r.r4 = -1;
        } else {
            r.r1 = p.x1;
            r.r2 = p.x2;
            r.r3 = p.x3;
            r.r4 = p.x4;
        }
    }

    @JCStressTest
    @Outcome(id = "-1, -1, -1, -1", expect = ACCEPTABLE, desc = "Not published yet.")
    @Outcome(id = "1, 2, 3, 4", expect = ACCEPTABLE, desc = "Complete object.")
    @Outcome(expect = ACCEPTABLE_INTERESTING, desc = "Partially constructed object.")
    @State
    public static class PlainPublication {
        int v = 1;
        Payload payload;

        @Actor
        public void writer() {
            payload = new Payload(v);
        }

        @Actor
        public void reader(IIII_Result r) {
            read(payload, r);
        }
    }

    @JCStressTest
    @Outcome(id = "-1, -1, -1, -1", expect = ACCEPTABLE, desc = "Not published yet.")
    @Outcome(id = "1, 2, 3, 4", expect = ACCEPTABLE, desc = "Complete object.")
    @Outcome(expect = ACCEPTABLE_INTERESTING, desc = "Partially constructed object.")
    @State
    public static class OpaquePublication {
        private static final VarHandle VH;

        static {
            try {
                VH = MethodHandles.lookup()
                        .findVarHandle(OpaquePublication.class, "payload", Payload.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        int v = 1;
        Payload payload;

        @Actor
        public void writer() {
            VH.setOpaque(this, new Payload(v));
        }

        @Actor
        public void reader(IIII_Result r) {
            read((Payload) VH.getOpaque(this), r);
        }
    }

    @JCStressTest
    @Outcome(id = "-1, -1, -1, -1", expect = ACCEPTABLE, desc = "Not published yet.")
    @Outcome(id = "1, 2, 3, 4", expect = ACCEPTABLE, desc = "Complete object.")
    @Outcome(expect = FORBIDDEN, desc = "Partially constructed object.")
    @State
    public static class VolatilePublication {
        int v = 1;
        volatile Payload payload;

        @Actor
        public void writer() {
            payload = new Payload(v);
        }

        @Actor
        public void reader(IIII_Result r) {
            read(payload, r);
        }
    }

    @JCStressTest
    @Outcome(id = "-1, -1, -1, -1", expect = ACCEPTABLE, desc = "Not published yet.")
    @Outcome(id = "1, 2, 3, 4", expect = ACCEPTABLE, desc = "Complete object.")
    @Outcome(expect = FORBIDDEN, desc = "Partially constructed object.")
    @State
    public static class AcquireReleasePublication {
        private static final VarHandle VH;

        static {
            try {
                VH = MethodHandles.lookup()
                        .findVarHandle(AcquireReleasePublication.class, "payload", Payload.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        int v = 1;
        Payload payload;

        @Actor
        public void writer() {
            VH.setRelease(this, new Payload(v));
        }

        @Actor
        public void reader(IIII_Result r) {
            read((Payload) VH.getAcquire(this), r);
        }
    }

    @JCStressTest
    @Outcome(id = "-1, -1, -1, -1", expect = ACCEPTABLE, desc = "Not published yet.")
    @Outcome(id = "1, 2, 3, 4", expect = ACCEPTABLE, desc = "Complete object.")
    @Outcome(expect = FORBIDDEN, desc = "Partially constructed object.")
    @State
    public static class FinalFieldPublication {
        int v = 1;
        FinalPayload payload;

        @Actor
        public void writer() {
            payload = new FinalPayload(v);
        }

        @Actor
        public void reader(IIII_Result r) {
            read(payload, r);
        }
    }
}
