package android.databinding;

import android.app.Activity;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class DataBindingUtil {
    private static DataBindingComponent sDefaultComponent = null;
    private static DataBinderMapper sMapper = new DataBinderMapper();

    private DataBindingUtil() {
    }

    public static void setDefaultComponent(DataBindingComponent bindingComponent) {
        sDefaultComponent = bindingComponent;
    }

    public static DataBindingComponent getDefaultComponent() {
        return sDefaultComponent;
    }

    public static <T extends ViewDataBinding> T inflate(LayoutInflater inflater, int layoutId, @Nullable ViewGroup parent, boolean attachToParent) {
        return inflate(inflater, layoutId, parent, attachToParent, sDefaultComponent);
    }

    public static <T extends ViewDataBinding> T inflate(LayoutInflater inflater, int layoutId, @Nullable ViewGroup parent, boolean attachToParent, DataBindingComponent bindingComponent) {
        boolean useChildren;
        int startChildren = 0;
        if (parent == null || !attachToParent) {
            useChildren = false;
        } else {
            useChildren = true;
        }
        if (useChildren) {
            startChildren = parent.getChildCount();
        }
        View view = inflater.inflate(layoutId, parent, attachToParent);
        if (useChildren) {
            return bindToAddedViews(bindingComponent, parent, startChildren, layoutId);
        }
        return bind(bindingComponent, view, layoutId);
    }

    public static <T extends ViewDataBinding> T bind(View root) {
        return bind(root, sDefaultComponent);
    }

    public static <T extends ViewDataBinding> T bind(View root, DataBindingComponent bindingComponent) {
        T binding = getBinding(root);
        if (binding != null) {
            return binding;
        }
        Object tagObj = root.getTag();
        if (!(tagObj instanceof String)) {
            throw new IllegalArgumentException("View is not a binding layout");
        }
        int layoutId = sMapper.getLayoutId((String) tagObj);
        if (layoutId != 0) {
            return sMapper.getDataBinder(bindingComponent, root, layoutId);
        }
        throw new IllegalArgumentException("View is not a binding layout");
    }

    static <T extends ViewDataBinding> T bind(DataBindingComponent bindingComponent, View[] roots, int layoutId) {
        return sMapper.getDataBinder(bindingComponent, roots, layoutId);
    }

    static <T extends ViewDataBinding> T bind(DataBindingComponent bindingComponent, View root, int layoutId) {
        return sMapper.getDataBinder(bindingComponent, root, layoutId);
    }

    /* JADX WARNING: type inference failed for: r7v0, types: [android.view.ViewParent] */
    /* JADX WARNING: Multi-variable type inference failed */
    /* JADX WARNING: Unknown variable types count: 1 */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public static <T extends android.databinding.ViewDataBinding> T findBinding(android.view.View r14) {
        /*
            r10 = 0
            r8 = 1
            r9 = 0
            r13 = 47
            r12 = -1
        L_0x0006:
            if (r14 == 0) goto L_0x0060
            android.databinding.ViewDataBinding r0 = android.databinding.ViewDataBinding.getBinding(r14)
            if (r0 == 0) goto L_0x000f
        L_0x000e:
            return r0
        L_0x000f:
            java.lang.Object r5 = r14.getTag()
            boolean r11 = r5 instanceof java.lang.String
            if (r11 == 0) goto L_0x0052
            r6 = r5
            java.lang.String r6 = (java.lang.String) r6
            java.lang.String r11 = "layout"
            boolean r11 = r6.startsWith(r11)
            if (r11 == 0) goto L_0x0052
            java.lang.String r11 = "_0"
            boolean r11 = r6.endsWith(r11)
            if (r11 == 0) goto L_0x0052
            r11 = 6
            char r2 = r6.charAt(r11)
            r11 = 7
            int r4 = r6.indexOf(r13, r11)
            r1 = 0
            if (r2 != r13) goto L_0x0040
            if (r4 != r12) goto L_0x003e
            r1 = r8
        L_0x003a:
            if (r1 == 0) goto L_0x0052
            r0 = r10
            goto L_0x000e
        L_0x003e:
            r1 = r9
            goto L_0x003a
        L_0x0040:
            r11 = 45
            if (r2 != r11) goto L_0x003a
            if (r4 == r12) goto L_0x003a
            int r11 = r4 + 1
            int r3 = r6.indexOf(r13, r11)
            if (r3 != r12) goto L_0x0050
            r1 = r8
        L_0x004f:
            goto L_0x003a
        L_0x0050:
            r1 = r9
            goto L_0x004f
        L_0x0052:
            android.view.ViewParent r7 = r14.getParent()
            boolean r11 = r7 instanceof android.view.View
            if (r11 == 0) goto L_0x005e
            r14 = r7
            android.view.View r14 = (android.view.View) r14
            goto L_0x0006
        L_0x005e:
            r14 = 0
            goto L_0x0006
        L_0x0060:
            r0 = r10
            goto L_0x000e
        */
        throw new UnsupportedOperationException("Method not decompiled: android.databinding.DataBindingUtil.findBinding(android.view.View):android.databinding.ViewDataBinding");
    }

    public static <T extends ViewDataBinding> T getBinding(View view) {
        return ViewDataBinding.getBinding(view);
    }

    public static <T extends ViewDataBinding> T setContentView(Activity activity, int layoutId) {
        return setContentView(activity, layoutId, sDefaultComponent);
    }

    public static <T extends ViewDataBinding> T setContentView(Activity activity, int layoutId, DataBindingComponent bindingComponent) {
        activity.setContentView(layoutId);
        return bindToAddedViews(bindingComponent, (ViewGroup) activity.getWindow().getDecorView().findViewById(16908290), 0, layoutId);
    }

    public static String convertBrIdToString(int id) {
        return sMapper.convertBrIdToString(id);
    }

    private static <T extends ViewDataBinding> T bindToAddedViews(DataBindingComponent component, ViewGroup parent, int startChildren, int layoutId) {
        int endChildren = parent.getChildCount();
        int childrenAdded = endChildren - startChildren;
        if (childrenAdded == 1) {
            return bind(component, parent.getChildAt(endChildren - 1), layoutId);
        }
        View[] children = new View[childrenAdded];
        for (int i = 0; i < childrenAdded; i++) {
            children[i] = parent.getChildAt(i + startChildren);
        }
        return bind(component, children, layoutId);
    }
}
