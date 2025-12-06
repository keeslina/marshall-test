package android.support.v8.renderscript;

import android.os.Build;
import android.support.v8.renderscript.Allocation;
import android.support.v8.renderscript.Script;
import android.util.Log;
import android.util.Pair;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class ScriptGroup extends BaseObj {
    private static final int MIN_API_VERSION = 23;
    private static final String TAG = "ScriptGroup";
    private List<Closure> mClosures;
    IO[] mInputs;
    private List<Input> mInputs2;
    private String mName;
    /* access modifiers changed from: private */
    public ArrayList<Node> mNodes = new ArrayList<>();
    IO[] mOutputs;
    private Future[] mOutputs2;
    /* access modifiers changed from: private */
    public boolean mUseIncSupp = false;

    static class IO {
        Allocation mAllocation;
        Script.KernelID mKID;

        IO(Script.KernelID s) {
            this.mKID = s;
        }
    }

    static class ConnectLine {
        Allocation mAllocation;
        Type mAllocationType;
        Script.KernelID mFrom;
        Script.FieldID mToF;
        Script.KernelID mToK;

        ConnectLine(Type t, Script.KernelID from, Script.KernelID to) {
            this.mFrom = from;
            this.mToK = to;
            this.mAllocationType = t;
        }

        ConnectLine(Type t, Script.KernelID from, Script.FieldID to) {
            this.mFrom = from;
            this.mToF = to;
            this.mAllocationType = t;
        }
    }

    static class Node {
        int dagNumber;
        ArrayList<ConnectLine> mInputs = new ArrayList<>();
        ArrayList<Script.KernelID> mKernels = new ArrayList<>();
        Node mNext;
        int mOrder;
        ArrayList<ConnectLine> mOutputs = new ArrayList<>();
        Script mScript;
        boolean mSeen;

        Node(Script s) {
            this.mScript = s;
        }
    }

    public static final class Closure extends BaseObj {
        private static final String TAG = "Closure";
        private Object[] mArgs;
        private Map<Script.FieldID, Object> mBindings;
        private FieldPacker mFP;
        private Map<Script.FieldID, Future> mGlobalFuture;
        private Future mReturnFuture;
        private Allocation mReturnValue;

        Closure(long id, RenderScript rs) {
            super(id, rs);
        }

        Closure(RenderScript rs, Script.KernelID kernelID, Type returnType, Object[] args, Map<Script.FieldID, Object> globals) {
            super(0, rs);
            if (Build.VERSION.SDK_INT >= 23 || !rs.isUseNative()) {
                this.mArgs = args;
                this.mReturnValue = Allocation.createTyped(rs, returnType);
                this.mBindings = globals;
                this.mGlobalFuture = new HashMap();
                int numValues = args.length + globals.size();
                long[] fieldIDs = new long[numValues];
                long[] values = new long[numValues];
                int[] sizes = new int[numValues];
                long[] depClosures = new long[numValues];
                long[] depFieldIDs = new long[numValues];
                int i = 0;
                while (i < args.length) {
                    fieldIDs[i] = 0;
                    retrieveValueAndDependenceInfo(rs, i, (Script.FieldID) null, args[i], values, sizes, depClosures, depFieldIDs);
                    i++;
                }
                for (Map.Entry<Script.FieldID, Object> entry : globals.entrySet()) {
                    Object obj = entry.getValue();
                    Script.FieldID fieldID = entry.getKey();
                    fieldIDs[i] = fieldID.getID(rs);
                    retrieveValueAndDependenceInfo(rs, i, fieldID, obj, values, sizes, depClosures, depFieldIDs);
                    i++;
                }
                setID(rs.nClosureCreate(kernelID.getID(rs), this.mReturnValue.getID(rs), fieldIDs, values, sizes, depClosures, depFieldIDs));
                return;
            }
            throw new RSRuntimeException("ScriptGroup2 not supported in this API level");
        }

        Closure(RenderScript rs, Script.InvokeID invokeID, Object[] args, Map<Script.FieldID, Object> globals) {
            super(0, rs);
            if (Build.VERSION.SDK_INT >= 23 || !rs.isUseNative()) {
                this.mFP = FieldPacker.createFromArray(args);
                this.mArgs = args;
                this.mBindings = globals;
                this.mGlobalFuture = new HashMap();
                int numValues = globals.size();
                long[] fieldIDs = new long[numValues];
                long[] values = new long[numValues];
                int[] sizes = new int[numValues];
                long[] depClosures = new long[numValues];
                long[] depFieldIDs = new long[numValues];
                int i = 0;
                for (Map.Entry<Script.FieldID, Object> entry : globals.entrySet()) {
                    Object obj = entry.getValue();
                    Script.FieldID fieldID = entry.getKey();
                    fieldIDs[i] = fieldID.getID(rs);
                    retrieveValueAndDependenceInfo(rs, i, fieldID, obj, values, sizes, depClosures, depFieldIDs);
                    i++;
                }
                setID(rs.nInvokeClosureCreate(invokeID.getID(rs), this.mFP.getData(), fieldIDs, values, sizes));
                return;
            }
            throw new RSRuntimeException("ScriptGroup2 not supported in this API level");
        }

        private void retrieveValueAndDependenceInfo(RenderScript rs, int index, Script.FieldID fid, Object obj, long[] values, int[] sizes, long[] depClosures, long[] depFieldIDs) {
            if (obj instanceof Future) {
                Future f = (Future) obj;
                obj = f.getValue();
                depClosures[index] = f.getClosure().getID(rs);
                Script.FieldID fieldID = f.getFieldID();
                depFieldIDs[index] = fieldID != null ? fieldID.getID(rs) : 0;
            } else {
                depClosures[index] = 0;
                depFieldIDs[index] = 0;
            }
            if (obj instanceof Input) {
                Input unbound = (Input) obj;
                if (index < this.mArgs.length) {
                    unbound.addReference(this, index);
                } else {
                    unbound.addReference(this, fid);
                }
                values[index] = 0;
                sizes[index] = 0;
                return;
            }
            ValueAndSize vs = new ValueAndSize(rs, obj);
            values[index] = vs.value;
            sizes[index] = vs.size;
        }

        public Future getReturn() {
            if (this.mReturnFuture == null) {
                this.mReturnFuture = new Future(this, (Script.FieldID) null, this.mReturnValue);
            }
            return this.mReturnFuture;
        }

        public Future getGlobal(Script.FieldID field) {
            Future f = this.mGlobalFuture.get(field);
            if (f != null) {
                return f;
            }
            Object obj = this.mBindings.get(field);
            if (obj instanceof Future) {
                obj = ((Future) obj).getValue();
            }
            Future f2 = new Future(this, field, obj);
            this.mGlobalFuture.put(field, f2);
            return f2;
        }

        /* access modifiers changed from: package-private */
        public void setArg(int index, Object obj) {
            if (obj instanceof Future) {
                obj = ((Future) obj).getValue();
            }
            this.mArgs[index] = obj;
            ValueAndSize vs = new ValueAndSize(this.mRS, obj);
            this.mRS.nClosureSetArg(getID(this.mRS), index, vs.value, vs.size);
        }

        /* access modifiers changed from: package-private */
        public void setGlobal(Script.FieldID fieldID, Object obj) {
            if (obj instanceof Future) {
                obj = ((Future) obj).getValue();
            }
            this.mBindings.put(fieldID, obj);
            ValueAndSize vs = new ValueAndSize(this.mRS, obj);
            this.mRS.nClosureSetGlobal(getID(this.mRS), fieldID.getID(this.mRS), vs.value, vs.size);
        }

        private static final class ValueAndSize {
            public int size;
            public long value;

            public ValueAndSize(RenderScript rs, Object obj) {
                if (obj instanceof Allocation) {
                    this.value = ((Allocation) obj).getID(rs);
                    this.size = -1;
                } else if (obj instanceof Boolean) {
                    this.value = ((Boolean) obj).booleanValue() ? 1 : 0;
                    this.size = 4;
                } else if (obj instanceof Integer) {
                    this.value = ((Integer) obj).longValue();
                    this.size = 4;
                } else if (obj instanceof Long) {
                    this.value = ((Long) obj).longValue();
                    this.size = 8;
                } else if (obj instanceof Float) {
                    this.value = (long) Float.floatToRawIntBits(((Float) obj).floatValue());
                    this.size = 4;
                } else if (obj instanceof Double) {
                    this.value = Double.doubleToRawLongBits(((Double) obj).doubleValue());
                    this.size = 8;
                }
            }
        }
    }

    public static final class Future {
        Closure mClosure;
        Script.FieldID mFieldID;
        Object mValue;

        Future(Closure closure, Script.FieldID fieldID, Object value) {
            this.mClosure = closure;
            this.mFieldID = fieldID;
            this.mValue = value;
        }

        /* access modifiers changed from: package-private */
        public Closure getClosure() {
            return this.mClosure;
        }

        /* access modifiers changed from: package-private */
        public Script.FieldID getFieldID() {
            return this.mFieldID;
        }

        /* access modifiers changed from: package-private */
        public Object getValue() {
            return this.mValue;
        }
    }

    public static final class Input {
        List<Pair<Closure, Integer>> mArgIndex = new ArrayList();
        List<Pair<Closure, Script.FieldID>> mFieldID = new ArrayList();
        Object mValue;

        Input() {
        }

        /* access modifiers changed from: package-private */
        public void addReference(Closure closure, int index) {
            this.mArgIndex.add(Pair.create(closure, Integer.valueOf(index)));
        }

        /* access modifiers changed from: package-private */
        public void addReference(Closure closure, Script.FieldID fieldID) {
            this.mFieldID.add(Pair.create(closure, fieldID));
        }

        /* access modifiers changed from: package-private */
        public void set(Object value) {
            this.mValue = value;
            for (Pair<Closure, Integer> p : this.mArgIndex) {
                ((Closure) p.first).setArg(((Integer) p.second).intValue(), value);
            }
            for (Pair<Closure, Script.FieldID> p2 : this.mFieldID) {
                ((Closure) p2.first).setGlobal((Script.FieldID) p2.second, value);
            }
        }

        /* access modifiers changed from: package-private */
        public Object get() {
            return this.mValue;
        }
    }

    ScriptGroup(long id, RenderScript rs) {
        super(id, rs);
    }

    ScriptGroup(RenderScript rs, String name, List<Closure> closures, List<Input> inputs, Future[] outputs) {
        super(0, rs);
        if (Build.VERSION.SDK_INT >= 23 || !rs.isUseNative()) {
            this.mName = name;
            this.mClosures = closures;
            this.mInputs2 = inputs;
            this.mOutputs2 = outputs;
            long[] closureIDs = new long[closures.size()];
            for (int i = 0; i < closureIDs.length; i++) {
                closureIDs[i] = closures.get(i).getID(rs);
            }
            setID(rs.nScriptGroup2Create(name, rs.getApplicationContext().getCacheDir().toString(), closureIDs));
            return;
        }
        throw new RSRuntimeException("ScriptGroup2 not supported in this API level");
    }

    public Object[] execute(Object... inputs) {
        Object[] outputObjs = null;
        if (inputs.length < this.mInputs2.size()) {
            Log.e(TAG, toString() + " receives " + inputs.length + " inputs, " + "less than expected " + this.mInputs2.size());
        } else {
            if (inputs.length > this.mInputs2.size()) {
                Log.i(TAG, toString() + " receives " + inputs.length + " inputs, " + "more than expected " + this.mInputs2.size());
            }
            int i = 0;
            while (true) {
                if (i < this.mInputs2.size()) {
                    Object obj = inputs[i];
                    if ((obj instanceof Future) || (obj instanceof Input)) {
                        Log.e(TAG, toString() + ": input " + i + " is a future or unbound value");
                    } else {
                        this.mInputs2.get(i).set(obj);
                        i++;
                    }
                } else {
                    this.mRS.nScriptGroup2Execute(getID(this.mRS));
                    outputObjs = new Object[this.mOutputs2.length];
                    Future[] futureArr = this.mOutputs2;
                    int length = futureArr.length;
                    int i2 = 0;
                    int i3 = 0;
                    while (i2 < length) {
                        Object output = futureArr[i2].getValue();
                        if (output instanceof Input) {
                            output = ((Input) output).get();
                        }
                        outputObjs[i3] = output;
                        i2++;
                        i3++;
                    }
                }
            }
            Log.e(TAG, toString() + ": input " + i + " is a future or unbound value");
        }
        return outputObjs;
    }

    @Deprecated
    public void setInput(Script.KernelID s, Allocation a) {
        for (int ct = 0; ct < this.mInputs.length; ct++) {
            if (this.mInputs[ct].mKID == s) {
                this.mInputs[ct].mAllocation = a;
                if (!this.mUseIncSupp) {
                    this.mRS.nScriptGroupSetInput(getID(this.mRS), s.getID(this.mRS), this.mRS.safeID(a));
                    return;
                }
                return;
            }
        }
        throw new RSIllegalArgumentException("Script not found");
    }

    @Deprecated
    public void setOutput(Script.KernelID s, Allocation a) {
        for (int ct = 0; ct < this.mOutputs.length; ct++) {
            if (this.mOutputs[ct].mKID == s) {
                this.mOutputs[ct].mAllocation = a;
                if (!this.mUseIncSupp) {
                    this.mRS.nScriptGroupSetOutput(getID(this.mRS), s.getID(this.mRS), this.mRS.safeID(a));
                    return;
                }
                return;
            }
        }
        throw new RSIllegalArgumentException("Script not found");
    }

    @Deprecated
    public void execute() {
        if (!this.mUseIncSupp) {
            this.mRS.nScriptGroupExecute(getID(this.mRS));
            return;
        }
        for (int ct = 0; ct < this.mNodes.size(); ct++) {
            Node n = this.mNodes.get(ct);
            for (int ct2 = 0; ct2 < n.mOutputs.size(); ct2++) {
                ConnectLine l = n.mOutputs.get(ct2);
                if (l.mAllocation == null) {
                    Allocation alloc = Allocation.createTyped(this.mRS, l.mAllocationType, Allocation.MipmapControl.MIPMAP_NONE, 1);
                    l.mAllocation = alloc;
                    for (int ct3 = ct2 + 1; ct3 < n.mOutputs.size(); ct3++) {
                        if (n.mOutputs.get(ct3).mFrom == l.mFrom) {
                            n.mOutputs.get(ct3).mAllocation = alloc;
                        }
                    }
                }
            }
        }
        Iterator<Node> it = this.mNodes.iterator();
        while (it.hasNext()) {
            Node node = it.next();
            Iterator<Script.KernelID> it2 = node.mKernels.iterator();
            while (it2.hasNext()) {
                Script.KernelID kernel = it2.next();
                Allocation ain = null;
                Allocation aout = null;
                Iterator<ConnectLine> it3 = node.mInputs.iterator();
                while (it3.hasNext()) {
                    ConnectLine nodeInput = it3.next();
                    if (nodeInput.mToK == kernel) {
                        ain = nodeInput.mAllocation;
                    }
                }
                IO[] ioArr = this.mInputs;
                int length = ioArr.length;
                for (int i = 0; i < length; i++) {
                    IO sgInput = ioArr[i];
                    if (sgInput.mKID == kernel) {
                        ain = sgInput.mAllocation;
                    }
                }
                Iterator<ConnectLine> it4 = node.mOutputs.iterator();
                while (it4.hasNext()) {
                    ConnectLine nodeOutput = it4.next();
                    if (nodeOutput.mFrom == kernel) {
                        aout = nodeOutput.mAllocation;
                    }
                }
                IO[] ioArr2 = this.mOutputs;
                int length2 = ioArr2.length;
                for (int i2 = 0; i2 < length2; i2++) {
                    IO sgOutput = ioArr2[i2];
                    if (sgOutput.mKID == kernel) {
                        aout = sgOutput.mAllocation;
                    }
                }
                kernel.mScript.forEach(kernel.mSlot, ain, aout, (FieldPacker) null);
            }
        }
    }

    @Deprecated
    public static final class Builder {
        private int mKernelCount;
        private ArrayList<ConnectLine> mLines = new ArrayList<>();
        private ArrayList<Node> mNodes = new ArrayList<>();
        private RenderScript mRS;
        private boolean mUseIncSupp = false;

        public Builder(RenderScript rs) {
            this.mRS = rs;
        }

        private void validateCycle(Node target, Node original) {
            for (int ct = 0; ct < target.mOutputs.size(); ct++) {
                ConnectLine cl = target.mOutputs.get(ct);
                if (cl.mToK != null) {
                    Node tn = findNode(cl.mToK.mScript);
                    if (tn.equals(original)) {
                        throw new RSInvalidStateException("Loops in group not allowed.");
                    }
                    validateCycle(tn, original);
                }
                if (cl.mToF != null) {
                    Node tn2 = findNode(cl.mToF.mScript);
                    if (tn2.equals(original)) {
                        throw new RSInvalidStateException("Loops in group not allowed.");
                    }
                    validateCycle(tn2, original);
                }
            }
        }

        private void mergeDAGs(int valueUsed, int valueKilled) {
            for (int ct = 0; ct < this.mNodes.size(); ct++) {
                if (this.mNodes.get(ct).dagNumber == valueKilled) {
                    this.mNodes.get(ct).dagNumber = valueUsed;
                }
            }
        }

        private void validateDAGRecurse(Node n, int dagNumber) {
            if (n.dagNumber == 0 || n.dagNumber == dagNumber) {
                n.dagNumber = dagNumber;
                for (int ct = 0; ct < n.mOutputs.size(); ct++) {
                    ConnectLine cl = n.mOutputs.get(ct);
                    if (cl.mToK != null) {
                        validateDAGRecurse(findNode(cl.mToK.mScript), dagNumber);
                    }
                    if (cl.mToF != null) {
                        validateDAGRecurse(findNode(cl.mToF.mScript), dagNumber);
                    }
                }
                return;
            }
            mergeDAGs(n.dagNumber, dagNumber);
        }

        private void validateDAG() {
            for (int ct = 0; ct < this.mNodes.size(); ct++) {
                Node n = this.mNodes.get(ct);
                if (n.mInputs.size() == 0) {
                    if (n.mOutputs.size() != 0 || this.mNodes.size() <= 1) {
                        validateDAGRecurse(n, ct + 1);
                    } else {
                        throw new RSInvalidStateException("Groups cannot contain unconnected scripts");
                    }
                }
            }
            int dagNumber = this.mNodes.get(0).dagNumber;
            for (int ct2 = 0; ct2 < this.mNodes.size(); ct2++) {
                if (this.mNodes.get(ct2).dagNumber != dagNumber) {
                    throw new RSInvalidStateException("Multiple DAGs in group not allowed.");
                }
            }
        }

        private Node findNode(Script s) {
            for (int ct = 0; ct < this.mNodes.size(); ct++) {
                if (s == this.mNodes.get(ct).mScript) {
                    return this.mNodes.get(ct);
                }
            }
            return null;
        }

        private Node findNode(Script.KernelID k) {
            for (int ct = 0; ct < this.mNodes.size(); ct++) {
                Node n = this.mNodes.get(ct);
                for (int ct2 = 0; ct2 < n.mKernels.size(); ct2++) {
                    if (k == n.mKernels.get(ct2)) {
                        return n;
                    }
                }
            }
            return null;
        }

        public Builder addKernel(Script.KernelID k) {
            if (this.mLines.size() != 0) {
                throw new RSInvalidStateException("Kernels may not be added once connections exist.");
            }
            if (k.mScript.isIncSupp()) {
                this.mUseIncSupp = true;
            }
            if (findNode(k) == null) {
                this.mKernelCount++;
                Node n = findNode(k.mScript);
                if (n == null) {
                    n = new Node(k.mScript);
                    this.mNodes.add(n);
                }
                n.mKernels.add(k);
            }
            return this;
        }

        public Builder addConnection(Type t, Script.KernelID from, Script.FieldID to) {
            Node nf = findNode(from);
            if (nf == null) {
                throw new RSInvalidStateException("From script not found.");
            }
            Node nt = findNode(to.mScript);
            if (nt == null) {
                throw new RSInvalidStateException("To script not found.");
            }
            ConnectLine cl = new ConnectLine(t, from, to);
            this.mLines.add(new ConnectLine(t, from, to));
            nf.mOutputs.add(cl);
            nt.mInputs.add(cl);
            validateCycle(nf, nf);
            return this;
        }

        public Builder addConnection(Type t, Script.KernelID from, Script.KernelID to) {
            Node nf = findNode(from);
            if (nf == null) {
                throw new RSInvalidStateException("From script not found.");
            }
            Node nt = findNode(to);
            if (nt == null) {
                throw new RSInvalidStateException("To script not found.");
            }
            ConnectLine cl = new ConnectLine(t, from, to);
            this.mLines.add(new ConnectLine(t, from, to));
            nf.mOutputs.add(cl);
            nt.mInputs.add(cl);
            validateCycle(nf, nf);
            return this;
        }

        private boolean calcOrderRecurse(Node node0, int depth) {
            Node node1;
            node0.mSeen = true;
            if (node0.mOrder < depth) {
                node0.mOrder = depth;
            }
            boolean ret = true;
            Iterator<ConnectLine> it = node0.mOutputs.iterator();
            while (it.hasNext()) {
                ConnectLine link = it.next();
                if (link.mToF != null) {
                    node1 = findNode(link.mToF.mScript);
                } else {
                    node1 = findNode(link.mToK.mScript);
                }
                if (node1.mSeen) {
                    return false;
                }
                ret &= calcOrderRecurse(node1, node0.mOrder + 1);
            }
            return ret;
        }

        private boolean calcOrder() {
            boolean ret = true;
            Iterator<Node> it = this.mNodes.iterator();
            while (it.hasNext()) {
                Node n0 = it.next();
                if (n0.mInputs.size() == 0) {
                    Iterator<Node> it2 = this.mNodes.iterator();
                    while (it2.hasNext()) {
                        it2.next().mSeen = false;
                    }
                    ret &= calcOrderRecurse(n0, 1);
                }
            }
            Collections.sort(this.mNodes, new Comparator<Node>() {
                public int compare(Node n1, Node n2) {
                    return n1.mOrder - n2.mOrder;
                }
            });
            return ret;
        }

        public ScriptGroup create() {
            if (this.mNodes.size() == 0) {
                throw new RSInvalidStateException("Empty script groups are not allowed");
            }
            for (int ct = 0; ct < this.mNodes.size(); ct++) {
                this.mNodes.get(ct).dagNumber = 0;
            }
            validateDAG();
            ArrayList<IO> inputs = new ArrayList<>();
            ArrayList<IO> outputs = new ArrayList<>();
            long[] kernels = new long[this.mKernelCount];
            int idx = 0;
            for (int ct2 = 0; ct2 < this.mNodes.size(); ct2++) {
                Node n = this.mNodes.get(ct2);
                int ct22 = 0;
                while (ct22 < n.mKernels.size()) {
                    Script.KernelID kid = n.mKernels.get(ct22);
                    int idx2 = idx + 1;
                    kernels[idx] = kid.getID(this.mRS);
                    boolean hasInput = false;
                    boolean hasOutput = false;
                    for (int ct3 = 0; ct3 < n.mInputs.size(); ct3++) {
                        if (n.mInputs.get(ct3).mToK == kid) {
                            hasInput = true;
                        }
                    }
                    for (int ct32 = 0; ct32 < n.mOutputs.size(); ct32++) {
                        if (n.mOutputs.get(ct32).mFrom == kid) {
                            hasOutput = true;
                        }
                    }
                    if (!hasInput) {
                        inputs.add(new IO(kid));
                    }
                    if (!hasOutput) {
                        outputs.add(new IO(kid));
                    }
                    ct22++;
                    idx = idx2;
                }
            }
            if (idx != this.mKernelCount) {
                throw new RSRuntimeException("Count mismatch, should not happen.");
            }
            long id = 0;
            if (!this.mUseIncSupp) {
                long[] src = new long[this.mLines.size()];
                long[] dstk = new long[this.mLines.size()];
                long[] dstf = new long[this.mLines.size()];
                long[] types = new long[this.mLines.size()];
                for (int ct4 = 0; ct4 < this.mLines.size(); ct4++) {
                    ConnectLine cl = this.mLines.get(ct4);
                    src[ct4] = cl.mFrom.getID(this.mRS);
                    if (cl.mToK != null) {
                        dstk[ct4] = cl.mToK.getID(this.mRS);
                    }
                    if (cl.mToF != null) {
                        dstf[ct4] = cl.mToF.getID(this.mRS);
                    }
                    types[ct4] = cl.mAllocationType.getID(this.mRS);
                }
                id = this.mRS.nScriptGroupCreate(kernels, src, dstk, dstf, types);
                if (id == 0) {
                    throw new RSRuntimeException("Object creation error, should not happen.");
                }
            } else {
                calcOrder();
            }
            ScriptGroup scriptGroup = new ScriptGroup(id, this.mRS);
            scriptGroup.mOutputs = new IO[outputs.size()];
            for (int ct5 = 0; ct5 < outputs.size(); ct5++) {
                scriptGroup.mOutputs[ct5] = outputs.get(ct5);
            }
            scriptGroup.mInputs = new IO[inputs.size()];
            for (int ct6 = 0; ct6 < inputs.size(); ct6++) {
                scriptGroup.mInputs[ct6] = inputs.get(ct6);
            }
            ArrayList unused = scriptGroup.mNodes = this.mNodes;
            boolean unused2 = scriptGroup.mUseIncSupp = this.mUseIncSupp;
            return scriptGroup;
        }
    }

    public static final class Binding {
        private final Script.FieldID mField;
        private final Object mValue;

        public Binding(Script.FieldID field, Object value) {
            this.mField = field;
            this.mValue = value;
        }

        public Script.FieldID getField() {
            return this.mField;
        }

        public Object getValue() {
            return this.mValue;
        }
    }

    public static final class Builder2 {
        private static final String TAG = "ScriptGroup.Builder2";
        List<Closure> mClosures = new ArrayList();
        List<Input> mInputs = new ArrayList();
        RenderScript mRS;

        public Builder2(RenderScript rs) {
            this.mRS = rs;
        }

        private Closure addKernelInternal(Script.KernelID k, Type returnType, Object[] args, Map<Script.FieldID, Object> globalBindings) {
            Closure c = new Closure(this.mRS, k, returnType, args, globalBindings);
            this.mClosures.add(c);
            return c;
        }

        private Closure addInvokeInternal(Script.InvokeID invoke, Object[] args, Map<Script.FieldID, Object> globalBindings) {
            Closure c = new Closure(this.mRS, invoke, args, globalBindings);
            this.mClosures.add(c);
            return c;
        }

        public Input addInput() {
            Input unbound = new Input();
            this.mInputs.add(unbound);
            return unbound;
        }

        public Closure addKernel(Script.KernelID k, Type returnType, Object... argsAndBindings) {
            ArrayList<Object> args = new ArrayList<>();
            Map<Script.FieldID, Object> bindingMap = new HashMap<>();
            if (!seperateArgsAndBindings(argsAndBindings, args, bindingMap)) {
                return null;
            }
            return addKernelInternal(k, returnType, args.toArray(), bindingMap);
        }

        public Closure addInvoke(Script.InvokeID invoke, Object... argsAndBindings) {
            ArrayList<Object> args = new ArrayList<>();
            Map<Script.FieldID, Object> bindingMap = new HashMap<>();
            if (!seperateArgsAndBindings(argsAndBindings, args, bindingMap)) {
                return null;
            }
            return addInvokeInternal(invoke, args.toArray(), bindingMap);
        }

        public ScriptGroup create(String name, Future... outputs) {
            if (name == null || name.isEmpty() || name.length() > 100 || !name.equals(name.replaceAll("[^a-zA-Z0-9-]", EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR))) {
                throw new RSIllegalArgumentException("invalid script group name");
            }
            return new ScriptGroup(this.mRS, name, this.mClosures, this.mInputs, outputs);
        }

        private boolean seperateArgsAndBindings(Object[] argsAndBindings, ArrayList<Object> args, Map<Script.FieldID, Object> bindingMap) {
            int i = 0;
            while (i < argsAndBindings.length && !(argsAndBindings[i] instanceof Binding)) {
                args.add(argsAndBindings[i]);
                i++;
            }
            while (i < argsAndBindings.length) {
                if (!(argsAndBindings[i] instanceof Binding)) {
                    return false;
                }
                Binding b = argsAndBindings[i];
                bindingMap.put(b.getField(), b.getValue());
                i++;
            }
            return true;
        }
    }
}
