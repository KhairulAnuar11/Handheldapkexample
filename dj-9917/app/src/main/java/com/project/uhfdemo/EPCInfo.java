package com.project.uhfdemo;


import com.seuic.uhf.EPC;

public class EPCInfo {

    private String epc;
    private String tid;
    private int len;
    private int rssi;
    private int count;

    public EPCInfo(EPC epc) {
        this.epc = epc.getId();
        this.tid = epc.getEmbeded();
        this.len = epc.len;
        this.rssi = epc.rssi;
        this.count = epc.count;
    }

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public int getLen() {
        return len;
    }

    public void setLen(int len) {
        this.len = len;
    }

    public int getRssi() {
        return rssi;
    }

    public void setRssi(int rssi) {
        this.rssi = rssi;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
