package android.support.v8.renderscript;

import android.os.Build;
import android.support.v8.renderscript.Script;

public class ScriptIntrinsicHistogram extends ScriptIntrinsic {
    private static final int INTRINSIC_API_LEVEL = 19;
    private Allocation mOut;

    protected ScriptIntrinsicHistogram(long id, RenderScript rs) {
        super(id, rs);
    }

    public static ScriptIntrinsicHistogram create(RenderScript rs, Element e) {
        if (e.isCompatible(Element.U8_4(rs)) || e.isCompatible(Element.U8_3(rs)) || e.isCompatible(Element.U8_2(rs)) || e.isCompatible(Element.U8(rs))) {
            boolean mUseIncSupp = rs.isUseNative() && Build.VERSION.SDK_INT < 19;
            ScriptIntrinsicHistogram si = new ScriptIntrinsicHistogram(rs.nScriptIntrinsicCreate(9, e.getID(rs), mUseIncSupp), rs);
            si.setIncSupp(mUseIncSupp);
            return si;
        }
        throw new RSIllegalArgumentException("Unsupported element type.");
    }

    public void forEach(Allocation ain) {
        forEach(ain, (Script.LaunchOptions) null);
    }

    public void forEach(Allocation ain, Script.LaunchOptions opt) {
        if (ain.getType().getElement().getVectorSize() < this.mOut.getType().getElement().getVectorSize()) {
            throw new RSIllegalArgumentException("Input vector size must be >= output vector size.");
        } else if (ain.getType().getElement().isCompatible(Element.U8(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_2(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_3(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_4(this.mRS))) {
            forEach(0, ain, (Allocation) null, (FieldPacker) null, opt);
        } else {
            throw new RSIllegalArgumentException("Input type must be U8, U8_1, U8_2 or U8_4.");
        }
    }

    public void setDotCoefficients(float r, float g, float b, float a) {
        if (r < 0.0f || g < 0.0f || b < 0.0f || a < 0.0f) {
            throw new RSIllegalArgumentException("Coefficient may not be negative.");
        } else if (r + g + b + a > 1.0f) {
            throw new RSIllegalArgumentException("Sum of coefficients must be 1.0 or less.");
        } else {
            FieldPacker fp = new FieldPacker(16);
            fp.addF32(r);
            fp.addF32(g);
            fp.addF32(b);
            fp.addF32(a);
            setVar(0, fp);
        }
    }

    public void setOutput(Allocation aout) {
        this.mOut = aout;
        if (this.mOut.getType().getElement() != Element.U32(this.mRS) && this.mOut.getType().getElement() != Element.U32_2(this.mRS) && this.mOut.getType().getElement() != Element.U32_3(this.mRS) && this.mOut.getType().getElement() != Element.U32_4(this.mRS) && this.mOut.getType().getElement() != Element.I32(this.mRS) && this.mOut.getType().getElement() != Element.I32_2(this.mRS) && this.mOut.getType().getElement() != Element.I32_3(this.mRS) && this.mOut.getType().getElement() != Element.I32_4(this.mRS)) {
            throw new RSIllegalArgumentException("Output type must be U32 or I32.");
        } else if (this.mOut.getType().getX() == 256 && this.mOut.getType().getY() == 0 && !this.mOut.getType().hasMipmaps() && this.mOut.getType().getYuv() == 0) {
            setVar(1, (BaseObj) aout);
        } else {
            throw new RSIllegalArgumentException("Output must be 1D, 256 elements.");
        }
    }

    public void forEach_Dot(Allocation ain) {
        forEach_Dot(ain, (Script.LaunchOptions) null);
    }

    public void forEach_Dot(Allocation ain, Script.LaunchOptions opt) {
        if (this.mOut.getType().getElement().getVectorSize() != 1) {
            throw new RSIllegalArgumentException("Output vector size must be one.");
        } else if (ain.getType().getElement().isCompatible(Element.U8(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_2(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_3(this.mRS)) || ain.getType().getElement().isCompatible(Element.U8_4(this.mRS))) {
            forEach(1, ain, (Allocation) null, (FieldPacker) null, opt);
        } else {
            throw new RSIllegalArgumentException("Input type must be U8, U8_1, U8_2 or U8_4.");
        }
    }

    public Script.KernelID getKernelID_Separate() {
        return createKernelID(0, 3, (Element) null, (Element) null);
    }

    public Script.FieldID getFieldID_Input() {
        return createFieldID(1, (Element) null);
    }
}
