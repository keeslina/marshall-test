package javax.jmdns.impl;

import java.net.InetAddress;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public interface NameRegister {

    public enum NameType {
        HOST,
        SERVICE
    }

    boolean checkName(InetAddress inetAddress, String str, NameType nameType);

    String incrementName(InetAddress inetAddress, String str, NameType nameType);

    void register(InetAddress inetAddress, String str, NameType nameType);

    public static abstract class BaseRegister implements NameRegister {
        /* access modifiers changed from: protected */
        public String incrementNameWithDash(String name) {
            int hostNameCount;
            StringBuilder givenName = new StringBuilder(name.length() + 5);
            int plocal = name.indexOf(".local.");
            int punder = name.lastIndexOf(45);
            if (punder < 0) {
                hostNameCount = 1;
                givenName.append(name.substring(0, plocal));
            } else {
                try {
                    hostNameCount = Integer.parseInt(name.substring(punder + 1, plocal)) + 1;
                    givenName.append(name.substring(0, punder));
                } catch (Exception e) {
                    hostNameCount = 1;
                    givenName.append(name.substring(0, plocal));
                }
            }
            givenName.append('-');
            givenName.append(hostNameCount);
            givenName.append(".local.");
            return givenName.toString();
        }

        /* access modifiers changed from: protected */
        public String incrementNameWithParentesis(String name) {
            StringBuilder givenName = new StringBuilder(name.length() + 5);
            int l = name.lastIndexOf(40);
            int r = name.lastIndexOf(41);
            if (l < 0 || l >= r) {
                givenName.append(name);
                givenName.append(" (2)");
            } else {
                try {
                    givenName.append(name.substring(0, l));
                    givenName.append('(');
                    givenName.append(Integer.parseInt(name.substring(l + 1, r)) + 1);
                    givenName.append(')');
                } catch (NumberFormatException e) {
                    givenName.setLength(0);
                    givenName.append(name);
                    givenName.append(" (2)");
                }
            }
            return givenName.toString();
        }
    }

    public static class UniqueNamePerInterface extends BaseRegister {
        private final ConcurrentMap<InetAddress, String> _hostNames = new ConcurrentHashMap();
        private final ConcurrentMap<InetAddress, Set<String>> _serviceNames = new ConcurrentHashMap();

        public void register(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
            }
        }

        public boolean checkName(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
                case HOST:
                    String hostname = (String) this._hostNames.get(networkInterface);
                    if (hostname == null || !hostname.equals(name)) {
                        return false;
                    }
                    return true;
                case SERVICE:
                    Set<String> names = (Set) this._serviceNames.get(networkInterface);
                    return names != null && names.contains(name);
                default:
                    return false;
            }
        }

        public String incrementName(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
                case HOST:
                    return incrementNameWithDash(name);
                case SERVICE:
                    return incrementNameWithParentesis(name);
                default:
                    return name;
            }
        }
    }

    public static class UniqueNameAcrossInterface extends BaseRegister {
        public void register(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
            }
        }

        public boolean checkName(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
            }
            return false;
        }

        public String incrementName(InetAddress networkInterface, String name, NameType type) {
            switch (type) {
                case HOST:
                    return incrementNameWithDash(name);
                case SERVICE:
                    return incrementNameWithParentesis(name);
                default:
                    return name;
            }
        }
    }

    public static class Factory {
        private static volatile NameRegister _register;

        public static void setRegistry(NameRegister register) throws IllegalStateException {
            if (_register != null) {
                throw new IllegalStateException("The register can only be set once.");
            } else if (register != null) {
                _register = register;
            }
        }

        public static NameRegister getRegistry() {
            if (_register == null) {
                _register = new UniqueNamePerInterface();
            }
            return _register;
        }
    }
}
