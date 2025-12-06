package com.frontier_silicon.NetRemoteLib.Node;

import java.text.DecimalFormat;

public class NodePlayFrequency extends BasePlayFrequency {
    public NodePlayFrequency(Long value) {
        super(value);
    }

    public double getFrequencyInMHz() {
        return ((double) this.Value) / 1000.0d;
    }

    public String getFrequencyInMHzAsString() {
        return new DecimalFormat("#.00").format(getFrequencyInMHz());
    }

    public String getFrequencyForRadioDNS() {
        String frequencyAsString = new DecimalFormat("000.00").format(getFrequencyInMHz());
        return frequencyAsString.substring(0, 3) + frequencyAsString.substring(4, 6);
    }
}
