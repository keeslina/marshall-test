package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import java.util.HashMap;
import java.util.Map;

class NodeCacher {
    private final Map<String, NodeInfo> ListNodeCache = new HashMap();
    private final Map<Class, NodeInfo> NodeCache = new HashMap();

    NodeCacher() {
    }

    /* access modifiers changed from: protected */
    public NodeInfo GetCacheEntry(Class type) {
        NodeInfo result;
        Class nodeType = NodeDefs.Instance().GetNodeClass(NodeDefs.Instance().GetNodeName(type));
        NetRemote.assertTrue(Boolean.valueOf(nodeType != null));
        synchronized (this.NodeCache) {
            result = this.NodeCache.get(nodeType);
        }
        return result;
    }

    /* access modifiers changed from: package-private */
    public void updateCacheEntry(NodeInfo node) {
        NetRemote.assertTrue(Boolean.valueOf(node.IsCacheable() || node.IsNotifying()));
        if (node.IsCacheable() || node.IsNotifying()) {
            if (NodeDefs.IsBaseType(node.getClass())) {
                node = NodeDefs.Instance().ConvertBaseToNode(node);
            }
            synchronized (this.NodeCache) {
                if (this.NodeCache.containsKey(node.getClass())) {
                    this.NodeCache.remove(node.getClass());
                }
                this.NodeCache.put(node.getClass(), node);
            }
        }
    }

    /* access modifiers changed from: protected */
    public String GetListNodeCacheKey(Class type, String startKey, int maxItems) {
        return type.getName() + ":" + startKey + ":" + maxItems;
    }

    /* access modifiers changed from: protected */
    public NodeInfo GetListNodesCacheEntry(String key) {
        NodeInfo result;
        synchronized (this.ListNodeCache) {
            result = this.ListNodeCache.get(key);
        }
        return result;
    }

    /* access modifiers changed from: package-private */
    public void updateListNodesCacheEntry(String key, NodeInfo node) {
        NetRemote.assertTrue(Boolean.valueOf(node.IsCacheable()));
        if (node.IsCacheable()) {
            if (NodeDefs.IsBaseType(node.getClass())) {
                node = NodeDefs.Instance().ConvertBaseToNode(node);
            }
            synchronized (this.ListNodeCache) {
                if (this.ListNodeCache.containsKey(key)) {
                    this.ListNodeCache.remove(key);
                }
                this.ListNodeCache.put(key, node);
            }
        }
    }

    private void clearListNodesCache() {
        synchronized (this.ListNodeCache) {
            this.ListNodeCache.clear();
        }
    }

    public void ClearNodeCache() {
        NetRemote.log(2, "Node cache cleared.");
        synchronized (this.NodeCache) {
            this.NodeCache.clear();
        }
    }

    public void ClearNodeCache(Class[] nodeTypes) {
        synchronized (this.NodeCache) {
            for (Class type : nodeTypes) {
                if (this.NodeCache.containsKey(type)) {
                    this.NodeCache.remove(type);
                }
            }
        }
    }
}
