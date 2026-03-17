package com.project.uhfdemo;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import androidx.constraintlayout.widget.Constraints;

import com.seuic.scankey.IKeyEventCallback;
import com.seuic.scankey.ScanKeyService;
import com.seuic.scanner.Scanner;
import com.seuic.scanner.ScannerFactory;
import com.seuic.uhf.EPC;
import com.seuic.uhf.UHFService;

import java.util.List;

public class Utils {
    private static UHFService UTouchUHF;

    private static boolean init = false;
    private static Context context;
    private static boolean isEmulator = false;

    public static void setUHFService(UHFService UTouchUHF) {
        Utils.UTouchUHF = UTouchUHF;
    }


    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }


    /**
     * type 1:EPC 2:扫码
     */
    public interface CallBackInfo {
        void onCallBack(EPCInfo tag);

        void onCode(String code);

        void onHandlerStart();

//        void onHandlerFinish();
    }

    private static CallBackInfo callBackInfo;

    private static boolean isInventory = true;

//    private static void stopRFID() {
//        isInventory = false;
//    }

    /**
     * 在onDestroy中调用
     */
    public static void onDestroy() {
        if (UTouchUHF != null) {
            isInventory = false;
            UTouchUHF.close();
            UTouchUHF = null;
        }
    }

    /**
     * 单个扫描
     * */
    public static void statOneRFID(CallBackInfo callBackInfo) {
        if (UTouchUHF != null) {
            EPC epc = new EPC();
            if (UTouchUHF.inventoryOnce(epc, 100)) {
                EPCInfo epcInfo = new EPCInfo(epc);
                String EPC = epc.getId();
                Log.v("epc:", "" + EPC);
                Log.v("信号强度", "" + epc.rssi);
                if (EPC != null && !"".equals(EPC)) {
                    try {
//                        if (playBeep) {
//                            SoundTool.getInstance(context).playBeep(1);
//                        }
                        callBackInfo.onCallBack(epcInfo);
                    } catch (Exception e) {

                    }
                }
            }
        }
    }


    //开始读取标签
    //批量扫描
    public static void startRFID(CallBackInfo callBackInfo) {
        ///东集手持机
        if (UTouchUHF != null) {
            if (UTouchUHF.inventoryStart()) {
                Log.v("inventoryStart", "盘存开启成功");
                new Thread(() -> {
                    while (isInventory) {
                        try {
                            Thread.sleep(300);
                            List<EPC> epcList = UTouchUHF.getTagIDs();
                            UTouchUHF.setParameters(UHFService.PARAMETER_CLEAR_EPCLIST, 1);
                            if (epcList.size() > 0) {
                                try {
                                    String TID = "";
                                    Log.v("EPC列表长度", "" + epcList.size() + "列表内容:" + epcList);
                                    for (int i = 0; i < epcList.size(); i++) {
                                        if (epcList.get(i).getId() != null && epcList.get(i).getId().length() > 4) {
//                                            TID = epcList.get(i).getEmbeded();
//                                            if (TID.contains("000000000000000000000000") || TID.isEmpty()) {
//                                                Log.e("TID不可用", "" + TID + "强度:" + epcList.get(i).rssi);
//                                            } else {
                                            String EPC = epcList.get(i).getId();
//                                                if (playBeep) {
//                                                    SoundTool.getInstance(context).playBeep(1);
//                                                }
                                            EPCInfo epcInfo = new EPCInfo(epcList.get(i));
                                            callBackInfo.onCallBack(epcInfo);
//                                            }
                                        }
                                    }

                                } catch (Exception e) {

                                }
                            }
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
            } else {
                Log.v("inventoryStart", "盘存开启失败");
            }

        }
    }


    private static Scanner scanner;
    private static ScanKeyService mScanKeyService;
    private static IKeyEventCallback mCallback;

    /**
     * 初始化按键监听
     * context:上下文
     * playBeep:是否播放声音
     * readOne:是否读取单个标签
     * CallBackInfo:回调接口 EPC回调方法：onCallBack(EPC tag) 扫码回调方法：onCode(String code)
     * 调用此方法后，需要调用onDestroy()方法
     */
    public static void initKeyEventCallback(Context context, boolean readOne, CallBackInfo callBackInfo) {
        mScanKeyService = ScanKeyService.getInstance();
        mCallback = new IKeyEventCallback.Stub() {
            @Override
            public void onKeyDown(int i) throws RemoteException {
                Log.d("onKeyDown", "onKeyDown: " + i);
                //右侧扫描二维码按键键值
                if (i == 249 && scanner != null) {
                    scanner.startScan();
                }
                //握把处扫描标签按键键值
                if (i == 250) {
                    isInventory = true;
                    callBackInfo.onHandlerStart();
//                    if (readOne) {
//                        statOneRFID(callBackInfo);
//                    } else {
//                        startRFID(callBackInfo);
//                    }
                }
            }

            @Override
            public void onKeyUp(int i) throws RemoteException {
                Log.d("onKeyDown", "onKeyDown: " + i);
                if (i == 249 && scanner != null) {
                    scanner.stopScan();
                }
                if (i == 250 && init) {
                    isInventory = false;
//                    callBackInfo.onHandlerFinish();
//                    if (!readOne) {
//                        UTouchUHF.inventoryStop();
//                    }
                }
            }
        };
//            InitScanCallBack();
        Log.v("读取器监听摁键对象", "" + mCallback);
        if (mScanKeyService != null) {
            mScanKeyService.registerCallback(mCallback, "249,250");
        }
        scanner = ScannerFactory.getScanner(context);
        scanner.open();
        //扫描二维码回调
        scanner.setDecodeInfoCallBack(decodeInfo -> {
            String code = decodeInfo.barcode;
            callBackInfo.onCode(code);
        });
    }
}
