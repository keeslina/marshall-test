package com.frontier_silicon.NetRemoteLib.Node;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NodePlayInfoName extends BasePlayInfoName {
    public NodePlayInfoName(String value) {
        super(value);
    }

    public NodePlayFrequency getFrequencyFromName() {
        Matcher matcher = Pattern.compile("([0-9]+[.][0-9]+)MHz").matcher(this.Value);
        if (matcher.find()) {
            return new NodePlayFrequency(Long.valueOf((long) (Double.valueOf(matcher.group(1)).doubleValue() * 1000.0d)));
        }
        return null;
    }
}
