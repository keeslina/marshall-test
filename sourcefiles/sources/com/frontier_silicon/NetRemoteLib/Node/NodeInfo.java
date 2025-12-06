package com.frontier_silicon.NetRemoteLib.Node;

import java.util.ArrayList;
import java.util.List;

public interface NodeInfo {
    boolean IsCacheable();

    boolean IsNotifying();

    boolean IsReadOnly();

    boolean equals(NodeInfo nodeInfo);

    long getAddress();

    String getName();

    NodePrototype getPrototype();

    String toString();

    public static class NodePrototype {
        private List<Arg> Args;
        private boolean ListNode;

        public static class Arg {
            private int Length;
            private String Name;
            private ArgDataType Type;

            public enum ArgDataType {
                C8,
                E8,
                U8,
                U16,
                U32,
                S8,
                S16,
                S32
            }

            public String GetName() {
                return this.Name;
            }

            public ArgDataType GetType() {
                return this.Type;
            }

            public int GetLength() {
                return this.Length;
            }

            Arg(String name, ArgDataType type, int length) {
                this.Name = null;
                this.Type = null;
                this.Length = 0;
                this.Name = name;
                this.Type = type;
                this.Length = length;
            }

            Arg(ArgDataType type, int length) {
                this.Name = null;
                this.Type = null;
                this.Length = 0;
                this.Name = null;
                this.Type = type;
                this.Length = length;
            }

            Arg(ArgDataType type) {
                this.Name = null;
                this.Type = null;
                this.Length = 0;
                this.Name = null;
                this.Type = type;
                this.Length = 1;
            }
        }

        public boolean IsListNode() {
            return this.ListNode;
        }

        NodePrototype(Arg arg) {
            this.ListNode = false;
            this.Args = new ArrayList();
            this.ListNode = false;
            this.Args.add(arg);
        }

        NodePrototype(List<Arg> args) {
            this.ListNode = false;
            this.Args = new ArrayList();
            this.ListNode = true;
            this.Args = args;
        }

        public List<Arg> getArgs() {
            return this.Args;
        }
    }
}
