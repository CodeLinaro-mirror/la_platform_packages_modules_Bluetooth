/*
 * Copyright (C) 2019 The Linux Foundation
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.bluetooth;

import static java.util.Objects.requireNonNull;

import android.annotation.DurationMillisLong;
import android.annotation.FlaggedApi;
import android.annotation.IntDef;
import android.annotation.NonNull;
import android.annotation.Nullable;
import android.annotation.SystemApi;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.android.bluetooth.flags.Flags;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Set;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import android.annotation.SuppressLint;

/**
 * This class provides the System APIs to access the data of BQR event reported from firmware side.
 * Currently it supports five event types: Quality monitor event, Approaching LSTO event, A2DP
 * choppy event, SCO choppy event and Connect fail event. To know which kind of event is wrapped in
 * this {@link BluetoothQualityReport} object, you need to call {@link #getQualityReportId}.
 *
 * <ul>
 *   <li>For Quality monitor event, you can call {@link #getBqrCommon} to get a {@link
 *       BluetoothQualityReport.BqrCommon} object.
 *   <li>For Approaching LSTO event, you can call {@link #getBqrCommon} to get a {@link
 *       BluetoothQualityReport.BqrCommon} object, and call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrVsLsto} object.
 *   <li>For A2DP choppy event, you can call {@link #getBqrCommon} to get a {@link
 *       BluetoothQualityReport.BqrCommon} object, and call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrVsA2dpChoppy} object.
 *   <li>For SCO choppy event, you can call {@link #getBqrCommon} to get a {@link
 *       BluetoothQualityReport.BqrCommon} object, and call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrVsScoChoppy} object.
 *   <li>For Connect fail event, you can call {@link #getBqrCommon} to get a {@link
 *       BluetoothQualityReport.BqrCommon} object, and call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrConnectFail} object.
 *   <li>For Energy monitor event, you can call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrEnergyMonitor} object.
 *   <li>For RF stats event, you can call {@link #getBqrEvent} to get a {@link
 *       BluetoothQualityReport.BqrRfStats} object.
 * </ul>
 *
 * @hide
 */
@SystemApi
public final class BluetoothQualityReport implements Parcelable {
    private static final String TAG = BluetoothQualityReport.class.getSimpleName();

    /**
     * Quality report ID: Monitor.
     *
     * @hide
     */
    @SystemApi public static final int QUALITY_REPORT_ID_MONITOR = 0x01;

    /**
     * Quality report ID: Approaching LSTO.
     *
     * @hide
     */
    @SystemApi public static final int QUALITY_REPORT_ID_APPROACH_LSTO = 0x02;

    /**
     * Quality report ID: A2DP choppy.
     *
     * @hide
     */
    @SystemApi public static final int QUALITY_REPORT_ID_A2DP_CHOPPY = 0x03;

    /**
     * Quality report ID: SCO choppy.
     *
     * @hide
     */
    @SystemApi public static final int QUALITY_REPORT_ID_SCO_CHOPPY = 0x04;

    // Report ID 0x05 is reserved for Root inflammation event,
    // which indicates a fatal error in the Bluetooth HAL or controller.
    // This event requires a Bluetooth stack restart and is not passed
    // to the framework. It is not explicitly defined as a System API
    // because it is handled internally within the Bluetooth stack.

    /**
     * Quality report ID: Energy Monitor.
     *
     * @hide
     */
    @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
    @SystemApi
    public static final int QUALITY_REPORT_ID_ENERGY_MONITOR = 0x06;

    // Report ID 0x07 is reserved for LE Audio Choppy events. This ID will be used
    // in a future version to indicate instances of choppy audio playback
    // experienced with LE Audio connections. It is currently not handled.
    /**
     * Quality report ID: Connect Fail.
     *
     * @hide
     */
    @SystemApi public static final int QUALITY_REPORT_ID_CONN_FAIL = 0x08;

    /**
     * Quality report ID: RF Stats.
     *
     * @hide
     */
    @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
    @SystemApi
    public static final int QUALITY_REPORT_ID_RF_STATS = 0x09;

    /**
     * Quality report ID: RF Stats.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_RF_ADVANCED_STATS  = 0x0A;

    /**
     * Quality report ID: Controller Health Event.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT = 0x0B;

    /**
     * Quality report ID: Controller Health Monitor.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR = 0x0C;

    /**
     * Quality report ID: Vendor Specific.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_VENDOR_SPECIFIC = 0x10;

    /**
     * Vendor-specific sub-report ID: Discovery Monitoring.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_VS_DISC_MONITOR = 0x01;

    /**
     * Vendor-specific sub-report ID: Misc Monitoring.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_VS_MISC_MONITOR = 0x02;

    /**
     * Vendor-specific sub-report ID: DBIG Monitoring.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final int QUALITY_REPORT_ID_VS_DBIG_MONITOR = 0x04;

    /** @hide */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef(
            prefix = {"QUALITY_REPORT_ID"},
            value = {
                QUALITY_REPORT_ID_MONITOR,
                QUALITY_REPORT_ID_APPROACH_LSTO,
                QUALITY_REPORT_ID_A2DP_CHOPPY,
                QUALITY_REPORT_ID_SCO_CHOPPY,
                QUALITY_REPORT_ID_ENERGY_MONITOR,
                QUALITY_REPORT_ID_CONN_FAIL,
                QUALITY_REPORT_ID_RF_STATS,
                QUALITY_REPORT_ID_RF_ADVANCED_STATS,
                QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT,
                QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR,
                QUALITY_REPORT_ID_VENDOR_SPECIFIC,
            })
    public @interface QualityReportId {}

    private final String mAddr;
    private final int mLmpVer;
    private final int mLmpSubVer;
    private final int mManufacturerId;
    private final String mName;
    private final BluetoothClass mBluetoothClass;
    private final int mVersionSupported;
    private boolean mVendorBqr5;

    private final BqrCommon mBqrCommon;
    private BqrVsQualityMonitor mBqrVsQualityMonitor;
    private BqrVsLsto mBqrVsLsto;
    private BqrVsA2dpChoppy mBqrVsA2dpChoppy;
    private BqrVsScoChoppy mBqrVsScoChoppy;
    private BqrConnectFail mBqrConnectFail;
    private BqrEnergyMonitor mBqrEnergyMonitor;
    private BqrRfStats mBqrRfStats;
    private BqrControllerHealth mBqrControllerHealth;
    private BqrVsDiscoveryMonitoring mBqrVsDiscMonitoring;
    private BqrVsMiscMonitoring mBqrVsMiscMonitoring;
    private BqrVsDbigMonitoring mBqrVsDbigMonitoring;

    enum PacketType {
        INVALID,
        TYPE_ID,
        TYPE_NULL,
        TYPE_POLL,
        TYPE_FHS,
        TYPE_HV1,
        TYPE_HV2,
        TYPE_HV3,
        TYPE_DV,
        TYPE_EV3,
        TYPE_EV4,
        TYPE_EV5,
        TYPE_2EV3,
        TYPE_2EV5,
        TYPE_3EV3,
        TYPE_3EV5,
        TYPE_DM1,
        TYPE_DH1,
        TYPE_DM3,
        TYPE_DH3,
        TYPE_DM5,
        TYPE_DH5,
        TYPE_AUX1,
        TYPE_2DH1,
        TYPE_2DH3,
        TYPE_2DH5,
        TYPE_3DH1,
        TYPE_3DH3,
        TYPE_3DH5,
        TYPE_1M_PHY,
        TYPE_2M_PHY,
        TYPE_CODEC_PHYS2,
        TYPE_CODEC_PHYS8;

        private static final PacketType[] sAllValues = values();

        static PacketType fromOrdinal(int n) {
            if (n < sAllValues.length) {
                return sAllValues[n];
            }
            return INVALID;
        }
    }

    enum ConnState {
        CONN_IDLE(0x00),
        CONN_ACTIVE(0x81),
        CONN_HOLD(0x02),
        CONN_SNIFF_IDLE(0x03),
        CONN_SNIFF_ACTIVE(0x84),
        CONN_SNIFF_MASTER_TRANSITION(0x85),
        CONN_PARK(0x06),
        CONN_PARK_PEND(0x47),
        CONN_UNPARK_PEND(0x08),
        CONN_UNPARK_ACTIVE(0x89),
        CONN_DISCONNECT_PENDING(0x4A),
        CONN_PAGING(0x0B),
        CONN_PAGE_SCAN(0x0C),
        CONN_LOCAL_LOOPBACK(0x0D),
        CONN_LE_ACTIVE(0x0E),
        CONN_ANT_ACTIVE(0x0F),
        CONN_TRIGGER_SCAN(0x10),
        CONN_RECONNECTING(0x11),
        CONN_SEMI_CONN(0x12);

        private final int mValue;
        private static final ConnState[] sAllStates = values();

        ConnState(int val) {
            mValue = val;
        }

        public static String toString(int val) {
            for (ConnState state : sAllStates) {
                if (state.mValue == val) {
                    return state.toString();
                }
            }
            return "INVALID";
        }
    }

    enum LinkQuality {
        ULTRA_HIGH,
        HIGH,
        STANDARD,
        MEDIUM,
        LOW,
        INVALID;

        private static final LinkQuality[] sAllValues = values();

        static LinkQuality fromOrdinal(int n) {
            if (n < sAllValues.length - 1) {
                return sAllValues[n];
            }
            return INVALID;
        }
    }

    enum AirMode {
        uLaw,
        aLaw,
        CVSD,
        transparent_msbc,
        INVALID;

        private static final AirMode[] sAllValues = values();

        static AirMode fromOrdinal(int n) {
            if (n < sAllValues.length - 1) {
                return sAllValues[n];
            }
            return INVALID;
        }
    }

    private static final int BQR_VERSION_4_0 = 0x101;
    private static final int BQR_VERSION_5_0 = 0x103;
    private static final int BQR_VERSION_7_0 = 0x105;

    private static int getBqrCommonLength(int version) {
        if (version == 0) {
            return BqrCommon.BQR_COMMON_LEN;
        } else if (version < BQR_VERSION_4_0) {
            return 55;
        } else if (version <= BQR_VERSION_5_0) {
            return 79;
        } else if (version <= BQR_VERSION_7_0) {
            return 85;
        } else  {
           throw new IllegalArgumentException(TAG + ": unsupported version:" + version);
        }
    }

    private static final Set<Integer> REPORT_IDS_WITH_COMMON_PART = Set.of(
        QUALITY_REPORT_ID_MONITOR,
        QUALITY_REPORT_ID_APPROACH_LSTO,
        QUALITY_REPORT_ID_A2DP_CHOPPY,
        QUALITY_REPORT_ID_SCO_CHOPPY,
        QUALITY_REPORT_ID_CONN_FAIL
    );

    /**
     * Constructs a {@link BluetoothQualityReport} from raw byte data.
     *
     * <p>This constructor is intended for testing and internal use. It should not be used directly
     * in application code.
     */
    private BluetoothQualityReport(
            int versionSupported,
            String remoteAddr,
            int lmpVer,
            int lmpSubVer,
            int manufacturerId,
            String remoteName,
            BluetoothClass bluetoothClass,
            byte[] rawData) {
        mVersionSupported = versionSupported;
        mAddr = remoteAddr;
        mLmpVer = lmpVer;
        mLmpSubVer = lmpSubVer;
        mManufacturerId = manufacturerId;
        mName = remoteName;
        mBluetoothClass = bluetoothClass;

        mBqrCommon = new BqrCommon(rawData, 0, versionSupported);
        int id = mBqrCommon.getQualityReportId();
        int vsPartOffset = -1;
        if (REPORT_IDS_WITH_COMMON_PART.contains(id)) {
            vsPartOffset = getBqrCommonLength(versionSupported);
        }

        if (id == QUALITY_REPORT_ID_MONITOR) {
           if(versionSupported == BQR_VERSION_7_0 && rawData.length > vsPartOffset)
             mBqrVsQualityMonitor = new BqrVsQualityMonitor(rawData, vsPartOffset, versionSupported);
           else
             return;
           return;
        }
        if (id == QUALITY_REPORT_ID_APPROACH_LSTO) {
            mBqrVsLsto = new BqrVsLsto(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_A2DP_CHOPPY) {
            mBqrVsA2dpChoppy = new BqrVsA2dpChoppy(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_SCO_CHOPPY) {
            mBqrVsScoChoppy = new BqrVsScoChoppy(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_CONN_FAIL) {
            mBqrConnectFail = new BqrConnectFail(rawData, vsPartOffset);
        } else {
            if (Flags.supportBluetoothQualityReportV6()) {
                if (id == QUALITY_REPORT_ID_ENERGY_MONITOR) {
                    mBqrEnergyMonitor = new BqrEnergyMonitor(rawData, 1);
                    return;
                } else if (id == QUALITY_REPORT_ID_RF_STATS || id == QUALITY_REPORT_ID_RF_ADVANCED_STATS) {
                    mBqrRfStats = new BqrRfStats(rawData, 1);
                    return;
                }
            }
            if(true){ // flag to check for v7
                if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT || id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR) {
                    mBqrControllerHealth = new BqrControllerHealth(rawData, 0);
                    return;
                }
            }
            throw new IllegalArgumentException(TAG + ": unknown quality report id:" + id);
        }
    }

    // Vendor BQR5 constructor — used when QC vendor BQR5 bit is set in SoC add-on features.
    // QC controllers using this path emit events with a 55-byte common section regardless of
    // the advertised vendor_cap_supported_version.
    private BluetoothQualityReport(
            int versionSupported,
            String remoteAddr,
            int lmpVer,
            int lmpSubVer,
            int manufacturerId,
            String remoteName,
            BluetoothClass bluetoothClass,
            byte[] rawData,
            boolean vendorBqr5) {
        mVersionSupported = versionSupported;
        mVendorBqr5 = vendorBqr5;
        mAddr = remoteAddr;
        mLmpVer = lmpVer;
        mLmpSubVer = lmpSubVer;
        mManufacturerId = manufacturerId;
        mName = remoteName;
        mBluetoothClass = bluetoothClass;

        mBqrCommon = new BqrCommon(rawData, 0, vendorBqr5);
        int id = mBqrCommon.getQualityReportId();

        // In the vendor BQR5 protocol the common section is always 55 bytes.
        final int vsPartOffset = BqrCommon.BQR_VENDOR_COMMON_LEN;

        if (vendorBqr5 && id == QUALITY_REPORT_ID_MONITOR) {
            // Only construct the quality monitor extension if there are enough bytes
            // beyond the 55-byte common section. A non-extended MONITOR event from a
            // QC BQR5 controller may be exactly 55 bytes and carry no extra payload.
            if (rawData.length > vsPartOffset) {
                mBqrVsQualityMonitor = new BqrVsQualityMonitor(rawData, vsPartOffset, versionSupported);
            }
        } else if (!vendorBqr5 && id == QUALITY_REPORT_ID_MONITOR) {
            return;
        } else if (id == QUALITY_REPORT_ID_APPROACH_LSTO) {
            mBqrVsLsto = new BqrVsLsto(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_A2DP_CHOPPY) {
            mBqrVsA2dpChoppy = new BqrVsA2dpChoppy(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_SCO_CHOPPY) {
            mBqrVsScoChoppy = new BqrVsScoChoppy(rawData, vsPartOffset);
        } else if (id == QUALITY_REPORT_ID_CONN_FAIL) {
            mBqrConnectFail = new BqrConnectFail(rawData, vsPartOffset);
        } else if (vendorBqr5 && id == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
            int vsId = mBqrCommon.getVendorQualityReportId();
            if (vsId == QUALITY_REPORT_ID_VS_DISC_MONITOR) {
                mBqrVsDiscMonitoring = new BqrVsDiscoveryMonitoring(rawData, 2);
            } else if (vsId == QUALITY_REPORT_ID_VS_MISC_MONITOR) {
                mBqrVsMiscMonitoring = new BqrVsMiscMonitoring(rawData, 2);
            } else if (vsId == QUALITY_REPORT_ID_VS_DBIG_MONITOR) {
                mBqrVsDbigMonitoring = new BqrVsDbigMonitoring(rawData, 2);
            }
        } else {
            throw new IllegalArgumentException(TAG + ": unknown quality report id:" + id);
        }
    }

    private BluetoothQualityReport(Parcel in) {
        mVersionSupported = in.readInt();
        mVendorBqr5 = in.readBoolean();
        mAddr = in.readString();
        mLmpVer = in.readInt();
        mLmpSubVer = in.readInt();
        mManufacturerId = in.readInt();
        mName = in.readString();
        mBluetoothClass = new BluetoothClass(in.readInt());

        mBqrCommon = new BqrCommon(in);
        int id = mBqrCommon.getQualityReportId();

        if (id == QUALITY_REPORT_ID_MONITOR) {
            if (mVendorBqr5 || mVersionSupported == BQR_VERSION_7_0)
                mBqrVsQualityMonitor = new BqrVsQualityMonitor(in);
            else
                return;
        } else if (id == QUALITY_REPORT_ID_APPROACH_LSTO) {
            mBqrVsLsto = new BqrVsLsto(in);
        } else if (id == QUALITY_REPORT_ID_A2DP_CHOPPY) {
            mBqrVsA2dpChoppy = new BqrVsA2dpChoppy(in);
        } else if (id == QUALITY_REPORT_ID_SCO_CHOPPY) {
            mBqrVsScoChoppy = new BqrVsScoChoppy(in);
        } else if (id == QUALITY_REPORT_ID_CONN_FAIL) {
            mBqrConnectFail = new BqrConnectFail(in);
        } else if (mVendorBqr5 && id == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
            int vsId = mBqrCommon.getVendorQualityReportId();
            if (vsId == QUALITY_REPORT_ID_VS_DISC_MONITOR) {
                mBqrVsDiscMonitoring = new BqrVsDiscoveryMonitoring(in);
            } else if (vsId == QUALITY_REPORT_ID_VS_MISC_MONITOR) {
                mBqrVsMiscMonitoring = new BqrVsMiscMonitoring(in);
            } else if (vsId == QUALITY_REPORT_ID_VS_DBIG_MONITOR) {
                mBqrVsDbigMonitoring = new BqrVsDbigMonitoring(in);
            }
        }

        if (Flags.supportBluetoothQualityReportV6()) {
            if (id == QUALITY_REPORT_ID_ENERGY_MONITOR) {
                mBqrEnergyMonitor = new BqrEnergyMonitor(in);
            } else if (id == QUALITY_REPORT_ID_RF_STATS || id == QUALITY_REPORT_ID_RF_ADVANCED_STATS) {
                mBqrRfStats = new BqrRfStats(in);
            }
        }

        if(true){ // flag to check for v7
            if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT || id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR) {
                mBqrControllerHealth = new BqrControllerHealth(in);
            }
        }
    }

    /**
     * Get the quality report id.
     *
     * @hide
     */
    @SystemApi
    public @QualityReportId int getQualityReportId() {
        return mBqrCommon.getQualityReportId();
    }

    /**
     * Get the vendor-specific sub-report id (only valid when {@link #getQualityReportId()} ==
     * {@link #QUALITY_REPORT_ID_VENDOR_SPECIFIC}).
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public int getVendorQualityReportId() {
        return mBqrCommon.getVendorQualityReportId();
    }

    /**
     * Returns true if this report was built using the QC vendor BQR5 parsing path.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public boolean isVendorBqr5() {
        return mVendorBqr5;
    }

    /**
     * Get the string of the quality report id.
     *
     * @return the string of the id
     * @hide
     */
    @SystemApi
    public static @NonNull String qualityReportIdToString(@QualityReportId int id) {
        return BqrCommon.qualityReportIdToString(id);
    }

    /**
     * Get bluetooth address of remote device in this report.
     *
     * @return bluetooth address of remote device
     * @hide
     */
    @SystemApi
    public @Nullable String getRemoteAddress() {
        return mAddr;
    }

    /**
     * Get LMP version of remote device in this report.
     *
     * @return LMP version of remote device
     * @hide
     */
    @SystemApi
    public int getLmpVersion() {
        return mLmpVer;
    }

    /**
     * Get LMP subVersion of remote device in this report.
     *
     * @return LMP subVersion of remote device
     * @hide
     */
    @SystemApi
    public int getLmpSubVersion() {
        return mLmpSubVer;
    }

    /**
     * Get manufacturer id of remote device in this report.
     *
     * @return manufacturer id of remote device
     * @hide
     */
    @SystemApi
    public int getManufacturerId() {
        return mManufacturerId;
    }

    /**
     * Get the name of remote device in this report.
     *
     * @return the name of remote device
     * @hide
     */
    @SystemApi
    public @Nullable String getRemoteName() {
        return mName;
    }

    /**
     * Get the class of remote device in this report.
     *
     * @return the class of remote device
     * @hide
     */
    @SystemApi
    public @Nullable BluetoothClass getBluetoothClass() {
        return mBluetoothClass;
    }

    /**
     * Get the {@link BluetoothQualityReport.BqrCommon} object.
     *
     * @return the {@link BluetoothQualityReport.BqrCommon} object.
     * @hide
     */
    @SystemApi
    public @Nullable BqrCommon getBqrCommon() {
        return mBqrCommon;
    }

    /**
     * Get the event data object based on current Quality Report Id. If the report id is {@link
     * #QUALITY_REPORT_ID_MONITOR}, this returns a {@link BluetoothQualityReport.BqrCommon} object.
     * If the report id is {@link #QUALITY_REPORT_ID_APPROACH_LSTO}, this returns a {@link
     * BluetoothQualityReport.BqrVsLsto} object. If the report id is {@link
     * #QUALITY_REPORT_ID_A2DP_CHOPPY}, this returns a {@link
     * BluetoothQualityReport.BqrVsA2dpChoppy} object. If the report id is {@link
     * #QUALITY_REPORT_ID_SCO_CHOPPY}, this returns a {@link BluetoothQualityReport.BqrVsScoChoppy}
     * object. If the report id is {@link #QUALITY_REPORT_ID_CONN_FAIL}, this returns a {@link
     * BluetoothQualityReport.BqrConnectFail} object. If the report id is none of the above, this
     * returns {@code null}.
     *
     * @return the event data object based on the quality report id
     * @hide
     */
    @SystemApi
    public @Nullable Parcelable getBqrEvent() {
        if (mBqrCommon == null) {
            return null;
        }
        int id = mBqrCommon.getQualityReportId();

        if (Flags.supportBluetoothQualityReportV6()) {
            if (id == QUALITY_REPORT_ID_ENERGY_MONITOR) {
                return mBqrEnergyMonitor;
            } else if (id == QUALITY_REPORT_ID_RF_STATS || id == QUALITY_REPORT_ID_RF_ADVANCED_STATS ) {
                return mBqrRfStats;
            }
        }

        if(true){ //flag to check v7
            if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT || id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR) {
                return mBqrControllerHealth;
            }
        }

        switch (id) {
            case QUALITY_REPORT_ID_MONITOR:
                if (mVendorBqr5 || mVersionSupported == BQR_VERSION_7_0) {
                    return mBqrVsQualityMonitor;
                } else {
                    return mBqrCommon;
                }
            case QUALITY_REPORT_ID_APPROACH_LSTO:
                return mBqrVsLsto;
            case QUALITY_REPORT_ID_A2DP_CHOPPY:
                return mBqrVsA2dpChoppy;
            case QUALITY_REPORT_ID_SCO_CHOPPY:
                return mBqrVsScoChoppy;
            case QUALITY_REPORT_ID_CONN_FAIL:
                return mBqrConnectFail;
            case QUALITY_REPORT_ID_VENDOR_SPECIFIC:
                int vsId = mBqrCommon.getVendorQualityReportId();
                if (vsId == QUALITY_REPORT_ID_VS_DISC_MONITOR) {
                    return mBqrVsDiscMonitoring;
                } else if (vsId == QUALITY_REPORT_ID_VS_MISC_MONITOR) {
                    return mBqrVsMiscMonitoring;
                } else if (vsId == QUALITY_REPORT_ID_VS_DBIG_MONITOR) {
                    return mBqrVsDbigMonitoring;
                } else {
                    return null;
                }
            default:
                return null;
        }
    }

    /** @hide */
    @SystemApi
    public static final @NonNull Parcelable.Creator<BluetoothQualityReport> CREATOR =
            new Parcelable.Creator<BluetoothQualityReport>() {
                public BluetoothQualityReport createFromParcel(Parcel in) {
                    return new BluetoothQualityReport(in);
                }

                public BluetoothQualityReport[] newArray(int size) {
                    return new BluetoothQualityReport[size];
                }
            };

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Write BluetoothQualityReport to parcel.
     *
     * @hide
     */
    @SystemApi
    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        out.writeInt(mVersionSupported);
        out.writeBoolean(mVendorBqr5);
        BluetoothUtils.writeStringToParcel(out, mAddr);
        out.writeInt(mLmpVer);
        out.writeInt(mLmpSubVer);
        out.writeInt(mManufacturerId);
        BluetoothUtils.writeStringToParcel(out, mName);
        out.writeInt(mBluetoothClass.getClassOfDevice());
        mBqrCommon.writeToParcel(out, flags);
        int id = mBqrCommon.getQualityReportId();

        if (id == QUALITY_REPORT_ID_MONITOR) {
            if (mVendorBqr5 || mVersionSupported == BQR_VERSION_7_0)
                mBqrVsQualityMonitor.writeToParcel(out, flags);
            else
                return;
        } else if (id == QUALITY_REPORT_ID_APPROACH_LSTO) {
            mBqrVsLsto.writeToParcel(out, flags);
        } else if (id == QUALITY_REPORT_ID_A2DP_CHOPPY) {
            mBqrVsA2dpChoppy.writeToParcel(out, flags);
        } else if (id == QUALITY_REPORT_ID_SCO_CHOPPY) {
            mBqrVsScoChoppy.writeToParcel(out, flags);
        } else if (id == QUALITY_REPORT_ID_CONN_FAIL) {
            mBqrConnectFail.writeToParcel(out, flags);
        } else if (mVendorBqr5 && id == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
            int vsId = mBqrCommon.getVendorQualityReportId();
            if (vsId == QUALITY_REPORT_ID_VS_DISC_MONITOR) {
                mBqrVsDiscMonitoring.writeToParcel(out, flags);
            } else if (vsId == QUALITY_REPORT_ID_VS_MISC_MONITOR) {
                mBqrVsMiscMonitoring.writeToParcel(out, flags);
            } else if (vsId == QUALITY_REPORT_ID_VS_DBIG_MONITOR) {
                mBqrVsDbigMonitoring.writeToParcel(out, flags);
            }
        }

        if (Flags.supportBluetoothQualityReportV6()) {
            if (id == QUALITY_REPORT_ID_ENERGY_MONITOR) {
                mBqrEnergyMonitor.writeToParcel(out, flags);
            } else if (id == QUALITY_REPORT_ID_RF_STATS || id == QUALITY_REPORT_ID_RF_ADVANCED_STATS) {
                mBqrRfStats.writeToParcel(out, flags);
            }
        }

        if(true){ //flag to check v7
            if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT || id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR) {
                mBqrControllerHealth.writeToParcel(out, flags);
            }
        }
    }

    /** BluetoothQualityReport to String. */
    @Override
    @NonNull
    public String toString() {
        String str;
        str =
                "BQR: {\n"
                        + ("  mVersion: " + mVersionSupported)
                        + ("  mAddr: " + mAddr)
                        + (", mLmpVer: " + String.format("0x%02X", mLmpVer))
                        + (", mLmpSubVer: " + String.format("0x%04X", mLmpSubVer))
                        + (", mManufacturerId: " + String.format("0x%04X", mManufacturerId))
                        + (", mName: " + mName)
                        + (", mBluetoothClass: " + mBluetoothClass.toString())
                        + ",\n"
                        + mBqrCommon
                        + "\n";

        int id = mBqrCommon.getQualityReportId();
        if (id == QUALITY_REPORT_ID_MONITOR) {
            if (mVendorBqr5 || mVersionSupported == BQR_VERSION_7_0)
                str = str + mBqrVsQualityMonitor + "\n}";
            else
                str = str + "}";
        } else if (id == QUALITY_REPORT_ID_APPROACH_LSTO) {
            str = str + mBqrVsLsto + "\n}";
        } else if (id == QUALITY_REPORT_ID_A2DP_CHOPPY) {
            str = str + mBqrVsA2dpChoppy + "\n}";
        } else if (id == QUALITY_REPORT_ID_SCO_CHOPPY) {
            str = str + mBqrVsScoChoppy + "\n}";
        } else if (id == QUALITY_REPORT_ID_CONN_FAIL) {
            str = str + mBqrConnectFail + "\n}";
        } else if (mVendorBqr5 && id == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
            int vsId = mBqrCommon.getVendorQualityReportId();
            if (vsId == QUALITY_REPORT_ID_VS_DISC_MONITOR) {
                str = str + mBqrVsDiscMonitoring + "\n}";
            } else if (vsId == QUALITY_REPORT_ID_VS_MISC_MONITOR) {
                str = str + mBqrVsMiscMonitoring + "\n}";
            } else if (vsId == QUALITY_REPORT_ID_VS_DBIG_MONITOR) {
                str = str + mBqrVsDbigMonitoring + "\n}";
            }
        }

        if (Flags.supportBluetoothQualityReportV6()) {
            if (id == QUALITY_REPORT_ID_ENERGY_MONITOR) {
                str = str + mBqrEnergyMonitor + "\n}";
            } else if (id == QUALITY_REPORT_ID_RF_STATS || id == QUALITY_REPORT_ID_RF_ADVANCED_STATS) {
                str = str + mBqrRfStats + "\n}";
            }
        }

        if(true) { // flag to check v7
            if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT || id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR) {
                str = str + mBqrControllerHealth + "\n}";
            }
        }

        return str;
    }

    /**
     * Builder for new instances of {@link BluetoothQualityReport}.
     *
     * @hide
     */
    @SystemApi
    public static final class Builder {
        private String remoteAddr = "00:00:00:00:00:00";
        private int lmpVer;
        private int lmpSubVer;
        private int manufacturerId;
        private String remoteName = "";
        private BluetoothClass bluetoothClass = new BluetoothClass(0);
        private int versionSupported;
        private final byte[] rawData;
        private boolean vendorBqr5;

        /**
         * Creates a new instance of {@link Builder}.
         *
         * @return The new instance
         * @throws NullPointerException if rawData is null
         * @hide
         */
        @SystemApi
        public Builder(@NonNull byte[] rawData) {
            this.rawData = requireNonNull(rawData);
        }

        /**
         * Sets the Remote Device Address (big-endian) attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param remoteAddr the Remote Device Address (big-endian) attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setRemoteAddress(@Nullable String remoteAddr) {
            if (!BluetoothAdapter.checkBluetoothAddress(remoteAddr)) {
                Log.d(TAG, "remote address is not a valid bluetooth address: " + remoteAddr);
            } else {
                this.remoteAddr = remoteAddr;
            }
            return this;
        }

        /**
         * Sets the Link Manager Protocol Version attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param lmpVer the Link Manager Protocol Version attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setLmpVersion(int lmpVer) {
            this.lmpVer = lmpVer;
            return this;
        }

        /**
         * Sets the Link Manager Protocol SubVersion attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param lmpSubVer the Link Manager Protocol SubVersion attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setLmpSubVersion(int lmpSubVer) {
            this.lmpSubVer = lmpSubVer;
            return this;
        }

        /**
         * Sets the Manufacturer Id attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param manufacturerId the Manufacturer Id attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setManufacturerId(int manufacturerId) {
            this.manufacturerId = manufacturerId;
            return this;
        }

        /**
         * Sets the Remote Device Name attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param remoteName the Remote Device Name attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setRemoteName(@Nullable String remoteName) {
            if (remoteName == null) {
                Log.d(TAG, "remote name is null");
            } else {
                this.remoteName = remoteName;
            }
            return this;
        }

        /**
         * Sets the Bluetooth Class of Remote Device attribute for the new instance of {@link
         * BluetoothQualityReport}.
         *
         * @param bluetoothClass the Remote Class of Device attribute
         * @hide
         */
        @NonNull
        @SystemApi
        public Builder setBluetoothClass(@Nullable BluetoothClass bluetoothClass) {
            if (bluetoothClass == null) {
                Log.d(TAG, "remote bluetooth class is null");
            } else {
                this.bluetoothClass = bluetoothClass;
            }
            return this;
        }

        /**
         * Sets vendor capability version.
         *
         * @param versionSupported vendor capability version
         * @hide
         */
        @NonNull
        public Builder setVersionSupported(int versionSupported) {
            this.versionSupported = versionSupported;
            return this;
        }

        /**
         * Sets whether QC vendor BQR5 parsing should be used for this report.
         *
         * @param vendorBqr5 true if the QC vendor BQR5 bit is set in SoC add-on features
         * @hide
         */
        @NonNull
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public Builder setVendorBqr5(boolean vendorBqr5) {
            this.vendorBqr5 = vendorBqr5;
            return this;
        }

        /**
         * Creates a new instance of {@link BluetoothQualityReport}.
         *
         * @return The new instance
         * @throws IllegalArgumentException Unsupported Quality Report Id or invalid raw data
         * @hide
         */
        @NonNull
        @SystemApi
        public BluetoothQualityReport build() {
            if (vendorBqr5) {
                return new BluetoothQualityReport(
                        versionSupported,
                        remoteAddr,
                        lmpVer,
                        lmpSubVer,
                        manufacturerId,
                        remoteName,
                        bluetoothClass,
                        rawData,
                        true);
            }
            return new BluetoothQualityReport(
                    versionSupported,
                    remoteAddr,
                    lmpVer,
                    lmpSubVer,
                    manufacturerId,
                    remoteName,
                    bluetoothClass,
                    rawData);
        }
    }

    /**
     * This class provides the System APIs to access the common part of BQR event.
     *
     * @hide
     */
    @SystemApi
    public static final class BqrCommon implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrCommon.class.getSimpleName();

        static final int BQR_COMMON_LEN = 85;
        // Length of the common section in QC vendor BQR5 events (same as legacy BQR4).
        static final int BQR_VENDOR_COMMON_LEN = 55;

        private final @QualityReportId int mQualityReportId;
        private int mVendorQualityReportId;
        private boolean mVendorBqr5;
        private int mPacketType;
        private int mConnectionHandle;
        private int mConnectionRole;
        private int mTxPowerLevel;
        private int mRssi;
        private int mSnr;
        private int mUnusedAfhChannelCount;
        private int mAfhSelectUnidealChannelCount;
        private int mLsto;
        private long mPiconetClock;
        private long mRetransmissionCount;
        private long mNoRxCount;
        private long mNakCount;
        private long mLastTxAckTimestamp;
        private long mFlowOffCount;
        private long mLastFlowOnTimestamp;
        private long mOverflowCount;
        private long mUnderflowCount;
        private String mAddr;
        private int mCalFailedItemCount;
        private long mTxTotalPackets;
        private long mTxUnackPackets;
        private long mTxFlushPackets;
        private long mTxLastSubeventPackets;
        private long mCrcErrorPackets;
        private long mRxDupPackets;
        private long mRxUnRecvPackets;
        private int mCoexInfoMask;

        private BqrCommon(byte[] rawData, int offset, int versionSupported) {
            mQualityReportId = rawData[0] & 0xFF;
            if ((mQualityReportId == QUALITY_REPORT_ID_ENERGY_MONITOR)
                      || (mQualityReportId == QUALITY_REPORT_ID_RF_STATS)
                      || (mQualityReportId == QUALITY_REPORT_ID_RF_ADVANCED_STATS)
                      || (mQualityReportId == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT)
                      || (mQualityReportId == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR)) {
                    return;
            }

            int commonLen = BluetoothQualityReport.getBqrCommonLength(versionSupported);

            if (rawData == null || rawData.length < offset + commonLen) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, commonLen).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            bqrBuf.get();
            mPacketType = bqrBuf.get() & 0xFF;
            mConnectionHandle = bqrBuf.getShort() & 0xFFFF;
            mConnectionRole = bqrBuf.get() & 0xFF;
            mTxPowerLevel = bqrBuf.get() & 0xFF;
            mRssi = bqrBuf.get();
            mSnr = bqrBuf.get();
            mUnusedAfhChannelCount = bqrBuf.get() & 0xFF;
            mAfhSelectUnidealChannelCount = bqrBuf.get() & 0xFF;
            mLsto = bqrBuf.getShort() & 0xFFFF;
            mPiconetClock = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRetransmissionCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mNoRxCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mNakCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLastTxAckTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            mFlowOffCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLastFlowOnTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            mOverflowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mUnderflowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            int currentOffset = bqrBuf.position();
            mAddr =
                    String.format(
                            "%02X:%02X:%02X:%02X:%02X:%02X",
                            bqrBuf.get(currentOffset + 5),
                            bqrBuf.get(currentOffset + 4),
                            bqrBuf.get(currentOffset + 3),
                            bqrBuf.get(currentOffset + 2),
                            bqrBuf.get(currentOffset + 1),
                            bqrBuf.get(currentOffset + 0));
            bqrBuf.position(currentOffset + 6);
            mCalFailedItemCount = bqrBuf.get() & 0xFF;
            if (bqrBuf.remaining() >= 24) {
                mTxTotalPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mTxUnackPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mTxFlushPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mTxLastSubeventPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mCrcErrorPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mRxDupPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
            } else {
                return;
            }
            if (bqrBuf.remaining() >= 6) {
                mRxUnRecvPackets = bqrBuf.getInt() & 0xFFFFFFFFL;
                mCoexInfoMask = bqrBuf.getShort() & 0xFFFF;
            } else {
                return;
            }
        }

        // Vendor BQR5 constructor — parses the 55-byte common section used by QC controllers.
        // For QUALITY_REPORT_ID_VENDOR_SPECIFIC only the 2-byte header (reportId + subId) exists.
        private BqrCommon(byte[] rawData, int offset, boolean vendorBqr5) {
            if (rawData == null || rawData.length < offset + 2) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);
            mVendorBqr5 = vendorBqr5;
            mQualityReportId = bqrBuf.get() & 0xFF;

            if (mQualityReportId == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
                mVendorQualityReportId = bqrBuf.get() & 0xFF;
                return;
            }

            if (rawData.length < offset + BQR_VENDOR_COMMON_LEN) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            mPacketType = bqrBuf.get() & 0xFF;
            mConnectionHandle = bqrBuf.getShort() & 0xFFFF;
            mConnectionRole = bqrBuf.get() & 0xFF;
            mTxPowerLevel = bqrBuf.get() & 0xFF;
            mRssi = bqrBuf.get();
            mSnr = bqrBuf.get();
            mUnusedAfhChannelCount = bqrBuf.get() & 0xFF;
            mAfhSelectUnidealChannelCount = bqrBuf.get() & 0xFF;
            mLsto = bqrBuf.getShort() & 0xFFFF;
            mPiconetClock = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRetransmissionCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mNoRxCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mNakCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLastTxAckTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            mFlowOffCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLastFlowOnTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            mOverflowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mUnderflowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            int currentOffset = bqrBuf.position();
            mAddr =
                    String.format(
                            "%02X:%02X:%02X:%02X:%02X:%02X",
                            bqrBuf.get(currentOffset + 5),
                            bqrBuf.get(currentOffset + 4),
                            bqrBuf.get(currentOffset + 3),
                            bqrBuf.get(currentOffset + 2),
                            bqrBuf.get(currentOffset + 1),
                            bqrBuf.get(currentOffset + 0));
            bqrBuf.position(currentOffset + 6);
            mCalFailedItemCount = bqrBuf.get() & 0xFF;
        }

        private BqrCommon(Parcel in) {
            mVendorBqr5 = in.readBoolean();
            mQualityReportId = in.readInt();
            if (mVendorBqr5 && mQualityReportId == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
                mVendorQualityReportId = in.readInt();
                return;
            }
            mPacketType = in.readInt();
            mConnectionHandle = in.readInt();
            mConnectionRole = in.readInt();
            mTxPowerLevel = in.readInt();
            mRssi = in.readInt();
            mSnr = in.readInt();
            mUnusedAfhChannelCount = in.readInt();
            mAfhSelectUnidealChannelCount = in.readInt();
            mLsto = in.readInt();
            mPiconetClock = in.readLong();
            mRetransmissionCount = in.readLong();
            mNoRxCount = in.readLong();
            mNakCount = in.readLong();
            mLastTxAckTimestamp = in.readLong();
            mFlowOffCount = in.readLong();
            mLastFlowOnTimestamp = in.readLong();
            mOverflowCount = in.readLong();
            mUnderflowCount = in.readLong();
            mAddr = in.readString();
            mCalFailedItemCount = in.readInt();
            if (!mVendorBqr5) {
                mTxTotalPackets = in.readLong();
                mTxUnackPackets = in.readLong();
                mTxFlushPackets = in.readLong();
                mTxLastSubeventPackets = in.readLong();
                mCrcErrorPackets = in.readLong();
                mRxDupPackets = in.readLong();
                mRxUnRecvPackets = in.readLong();
                mCoexInfoMask = in.readInt();
            }
        }

        @QualityReportId
        int getQualityReportId() {
            return mQualityReportId;
        }

        int getVendorQualityReportId() {
            return mVendorQualityReportId;
        }

        static String qualityReportIdToString(@QualityReportId int id) {

            if (Flags.supportBluetoothQualityReportV6()) {
                if (QUALITY_REPORT_ID_ENERGY_MONITOR == id) {
                    return "Energy Monitor";
                } else if (QUALITY_REPORT_ID_RF_STATS == id) {
                    return "RF Stats";
                } else if (id == QUALITY_REPORT_ID_RF_ADVANCED_STATS) {
                    return "RF Advanced Stats";
                }
            }

            if(true) { //flag to check for v7
                if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_EVENT)
                   return "Controller Health Event";

                if (id == QUALITY_REPORT_ID_CONTROLLER_HEALTH_MONITOR)
                   return "Controller Health Monitor";
            }

            switch (id) {
                case QUALITY_REPORT_ID_MONITOR:
                    return "Quality monitor";
                case QUALITY_REPORT_ID_APPROACH_LSTO:
                    return "Approaching LSTO";
                case QUALITY_REPORT_ID_A2DP_CHOPPY:
                    return "A2DP choppy";
                case QUALITY_REPORT_ID_SCO_CHOPPY:
                    return "SCO choppy";
                case QUALITY_REPORT_ID_CONN_FAIL:
                    return "Connect fail";
                case QUALITY_REPORT_ID_VENDOR_SPECIFIC:
                    return "Vendor specific";
                default:
                    return "INVALID";
            }
        }

        static String vendorQualityReportIdToString(int id) {
            switch (id) {
                case QUALITY_REPORT_ID_VS_DISC_MONITOR:
                    return "Discovery Monitor";
                case QUALITY_REPORT_ID_VS_MISC_MONITOR:
                    return "Misc Monitor";
                case QUALITY_REPORT_ID_VS_DBIG_MONITOR:
                    return "DBIG Monitor";
                default:
                    return "INVALID";
            }
        }

        /**
         * Get the packet type of the connection.
         *
         * @return the packet type
         * @hide
         */
        @SystemApi
        public int getPacketType() {
            return mPacketType;
        }

        /**
         * Get the string of packet type.
         *
         * @param packetType packet type of the connection
         * @return the string of packet type
         * @hide
         */
        @SystemApi
        public static @Nullable String packetTypeToString(int packetType) {
            PacketType type = PacketType.fromOrdinal(packetType);
            return type.toString();
        }

        /**
         * Get the connection handle of the connection.
         *
         * @return the connection handle
         * @hide
         */
        @SystemApi
        public int getConnectionHandle() {
            return mConnectionHandle;
        }

        /**
         * Connection role: central.
         *
         * @hide
         */
        @SystemApi public static final int CONNECTION_ROLE_CENTRAL = 0;

        /**
         * Connection role: peripheral.
         *
         * @hide
         */
        @SystemApi public static final int CONNECTION_ROLE_PERIPHERAL = 1;

        /** @hide */
        @Retention(RetentionPolicy.SOURCE)
        @IntDef(
                prefix = {"CONNECTION_ROLE"},
                value = {
                    CONNECTION_ROLE_CENTRAL,
                    CONNECTION_ROLE_PERIPHERAL,
                })
        public @interface ConnectionRole {}

        /**
         * Get the connection Role of the connection.
         *
         * @return the connection Role
         * @hide
         */
        @SystemApi
        @ConnectionRole
        public int getConnectionRole() {
            return mConnectionRole;
        }

        /**
         * Get the connection Role of the connection, "Central" or "Peripheral".
         *
         * @param connectionRole connection Role of the connection
         * @return the connection Role String
         * @hide
         */
        @SystemApi
        public static @NonNull String connectionRoleToString(int connectionRole) {
            if (connectionRole == CONNECTION_ROLE_CENTRAL) {
                return "Central";
            } else if (connectionRole == CONNECTION_ROLE_PERIPHERAL) {
                return "Peripheral";
            } else {
                return "INVALID:" + connectionRole;
            }
        }

        /**
         * Get the current transmit power level for the connection.
         *
         * @return the TX power level
         * @hide
         */
        @SystemApi
        public int getTxPowerLevel() {
            return mTxPowerLevel;
        }

        /**
         * Get the Received Signal Strength Indication (RSSI) value for the connection.
         *
         * @return the RSSI
         * @hide
         */
        @SystemApi
        public int getRssi() {
            return mRssi;
        }

        /**
         * Get the Signal-to-Noise Ratio (SNR) value for the connection.
         *
         * @return the SNR
         * @hide
         */
        @SystemApi
        public int getSnr() {
            return mSnr;
        }

        /**
         * Get the number of unused channels in AFH_channel_map.
         *
         * @return the number of unused channels
         * @hide
         */
        @SystemApi
        public int getUnusedAfhChannelCount() {
            return mUnusedAfhChannelCount;
        }

        /**
         * Get the number of the channels which are interfered and quality is bad but are still
         * selected for AFH.
         *
         * @return the number of the selected unideal channels
         * @hide
         */
        @SystemApi
        public int getAfhSelectUnidealChannelCount() {
            return mAfhSelectUnidealChannelCount;
        }

        /**
         * Get the current link supervision timeout setting. time_ms: N * 0.625 ms (1 slot).
         *
         * @return link supervision timeout value
         * @hide
         */
        @SystemApi
        public int getLsto() {
            return mLsto;
        }

        /**
         * Get the piconet clock for the specified Connection_Handle. time_ms: N * 0.3125 ms (1
         * Bluetooth Clock).
         *
         * @return the piconet clock
         * @hide
         */
        @SystemApi
        public long getPiconetClock() {
            return mPiconetClock;
        }

        /**
         * Get the count of retransmission.
         *
         * @return the count of retransmission
         * @hide
         */
        @SystemApi
        public long getRetransmissionCount() {
            return mRetransmissionCount;
        }

        /**
         * Get the count of no RX.
         *
         * @return the count of no RX
         * @hide
         */
        @SystemApi
        public long getNoRxCount() {
            return mNoRxCount;
        }

        /**
         * Get the count of NAK(Negative Acknowledge).
         *
         * @return the count of NAK
         * @hide
         */
        @SystemApi
        public long getNakCount() {
            return mNakCount;
        }

        /**
         * Get the timestamp of last TX ACK. time_ms: N * 0.3125 ms (1 Bluetooth Clock).
         *
         * @return the timestamp of last TX ACK
         * @hide
         */
        @SystemApi
        public long getLastTxAckTimestamp() {
            return mLastTxAckTimestamp;
        }

        /**
         * Get the count of flow-off.
         *
         * @return the count of flow-off
         * @hide
         */
        @SystemApi
        public long getFlowOffCount() {
            return mFlowOffCount;
        }

        /**
         * Get the timestamp of last flow-on.
         *
         * @return the timestamp of last flow-on
         * @hide
         */
        @SystemApi
        public long getLastFlowOnTimestamp() {
            return mLastFlowOnTimestamp;
        }

        /**
         * Get the buffer overflow count (how many bytes of TX data are dropped) since the last
         * event.
         *
         * @return the buffer overflow count
         * @hide
         */
        @SystemApi
        public long getOverflowCount() {
            return mOverflowCount;
        }

        /**
         * Get the buffer underflow count (in byte).
         *
         * @return the buffer underflow count
         * @hide
         */
        @SystemApi
        public long getUnderflowCount() {
            return mUnderflowCount;
        }

        /**
         * Get the count of calibration failed items.
         *
         * @return the count of calibration failure
         * @hide
         */
        @SystemApi
        public int getCalFailedItemCount() {
            return mCalFailedItemCount;
        }

        /**
         * Gets the total number of packets transmitted.
         *
         * @return the total number of transmitted packets
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getTxTotalPackets() {
            return mTxTotalPackets;
        }

        /**
         * Gets the number of transmitted packets that did not receive an acknowledgment.
         *
         * @return the number of unacknowledged packets
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getTxUnackPackets() {
            return mTxUnackPackets;
        }

        /**
         * Gets the number of packets that were not sent out by their flush point.
         *
         * @return the number of packets not sent due to flush
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getTxFlushPackets() {
            return mTxFlushPackets;
        }

        /**
         * Gets the number of CIS (Connected Isochronous Stream) Data PDUs transmitted by the Link
         * Layer in the last subevent of a CIS event.
         *
         * @return the number of CIS Data PDUs transmitted in the last subevent
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getTxLastSubeventPackets() {
            return mTxLastSubeventPackets;
        }

        /**
         * Gets the number of received packets with CRC (Cyclic Redundancy Check) errors since the
         * last event.
         *
         * @return the number of packets received with CRC errors
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getCrcErrorPackets() {
            return mCrcErrorPackets;
        }

        /**
         * Gets the number of duplicate (retransmitted) packets received since the last event.
         *
         * @return the number of duplicate packets received
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getRxDupPackets() {
            return mRxDupPackets;
        }

        /**
         * Gets the number of unreceived packets. This value corresponds to the parameter of the LE
         * Read ISO Link Quality command.
         *
         * @return the number of unreceived packets
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public long getRxUnRecvPackets() {
            return mRxUnRecvPackets;
        }

        /**
         * Gets the coexistence information mask.
         *
         * @return the coexistence information mask value
         * @hide
         */
        @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
        @SystemApi
        public int getCoexInfoMask() {
            return mCoexInfoMask;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Write BqrCommon to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeBoolean(mVendorBqr5);
            dest.writeInt(mQualityReportId);
            if (mVendorBqr5 && mQualityReportId == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
                dest.writeInt(mVendorQualityReportId);
                return;
            }
            dest.writeInt(mPacketType);
            dest.writeInt(mConnectionHandle);
            dest.writeInt(mConnectionRole);
            dest.writeInt(mTxPowerLevel);
            dest.writeInt(mRssi);
            dest.writeInt(mSnr);
            dest.writeInt(mUnusedAfhChannelCount);
            dest.writeInt(mAfhSelectUnidealChannelCount);
            dest.writeInt(mLsto);
            dest.writeLong(mPiconetClock);
            dest.writeLong(mRetransmissionCount);
            dest.writeLong(mNoRxCount);
            dest.writeLong(mNakCount);
            dest.writeLong(mLastTxAckTimestamp);
            dest.writeLong(mFlowOffCount);
            dest.writeLong(mLastFlowOnTimestamp);
            dest.writeLong(mOverflowCount);
            dest.writeLong(mUnderflowCount);
            BluetoothUtils.writeStringToParcel(dest, mAddr);
            dest.writeInt(mCalFailedItemCount);
            if (!mVendorBqr5) {
                dest.writeLong(mTxTotalPackets);
                dest.writeLong(mTxUnackPackets);
                dest.writeLong(mTxFlushPackets);
                dest.writeLong(mTxLastSubeventPackets);
                dest.writeLong(mCrcErrorPackets);
                dest.writeLong(mRxDupPackets);
                dest.writeLong(mRxUnRecvPackets);
                dest.writeInt(mCoexInfoMask);
            }
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrCommon> CREATOR =
                new Parcelable.Creator<BqrCommon>() {
                    public BqrCommon createFromParcel(Parcel in) {
                        return new BqrCommon(in);
                    }

                    public BqrCommon[] newArray(int size) {
                        return new BqrCommon[size];
                    }
                };

        /** BqrCommon to String. */
        @Override
        @NonNull
        public String toString() {
            String str;
            if (mVendorBqr5 && mQualityReportId == QUALITY_REPORT_ID_VENDOR_SPECIFIC) {
                str = "  BqrCommon: {\n"
                        + "    mQualityReportId: " + qualityReportIdToString(mQualityReportId)
                        + "(" + String.format("0x%02X", mQualityReportId) + ")"
                        + ", mVendorQualityReportId: "
                        + vendorQualityReportIdToString(mVendorQualityReportId)
                        + "(" + String.format("0x%02X", mVendorQualityReportId) + ")"
                        + "\n  }";
                return str;
            }
            str =
                    "  BqrCommon: {\n"
                            + "    mQualityReportId: "
                            + qualityReportIdToString(getQualityReportId())
                            + "("
                            + String.format("0x%02X", mQualityReportId)
                            + ")"
                            + ", mPacketType: "
                            + packetTypeToString(mPacketType)
                            + "("
                            + String.format("0x%02X", mPacketType)
                            + ")"
                            + ", mConnectionHandle: "
                            + String.format("0x%04X", mConnectionHandle)
                            + ", mConnectionRole: "
                            + getConnectionRole()
                            + "("
                            + mConnectionRole
                            + ")"
                            + ", mTxPowerLevel: "
                            + mTxPowerLevel
                            + ", mRssi: "
                            + mRssi
                            + ", mSnr: "
                            + mSnr
                            + ", mUnusedAfhChannelCount: "
                            + mUnusedAfhChannelCount
                            + ",\n"
                            + "    mAfhSelectUnidealChannelCount: "
                            + mAfhSelectUnidealChannelCount
                            + ", mLsto: "
                            + mLsto
                            + ", mPiconetClock: "
                            + String.format("0x%08X", mPiconetClock)
                            + ", mRetransmissionCount: "
                            + mRetransmissionCount
                            + ", mNoRxCount: "
                            + mNoRxCount
                            + ", mNakCount: "
                            + mNakCount
                            + ", mLastTxAckTimestamp: "
                            + String.format("0x%08X", mLastTxAckTimestamp)
                            + ", mFlowOffCount: "
                            + mFlowOffCount
                            + ",\n"
                            + "    mLastFlowOnTimestamp: "
                            + String.format("0x%08X", mLastFlowOnTimestamp)
                            + ", mOverflowCount: "
                            + mOverflowCount
                            + ", mUnderflowCount: "
                            + mUnderflowCount
                            + ", mAddr: "
                            + mAddr
                            + ", mCalFailedItemCount: "
                            + mCalFailedItemCount
                            + ",\n"
                            + "    mTxTotalPackets: "
                            + mTxTotalPackets
                            + ", mTxUnackPackets: "
                            + mTxUnackPackets
                            + ", mTxFlushPackets: "
                            + mTxFlushPackets
                            + ", mTxLastSubeventPackets: "
                            + mTxLastSubeventPackets
                            + ", mCrcErrorPackets: "
                            + mCrcErrorPackets
                            + ", mRxDupPackets: "
                            + mRxDupPackets
                            + ", mRxUnRecvPackets: "
                            + mRxUnRecvPackets
                            + ", mCoexInfoMask: "
                            + mCoexInfoMask
                            + "\n  }";

            return str;
        }
    }

    /**
     * This class provides the System APIs to access the vendor specific part of Approaching LSTO
     * event.
     *
     * @hide
     */
    @SystemApi
    public static final class BqrVsLsto implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrVsLsto.class.getSimpleName();

        // Base length: 1+4+4+2+2+2+4+4+1 = 26 bytes (mConnState through mPowerLevelInDbm)
        private static final int BQR_VS_LSTO_LEN = 26;

        private final int mConnState;
        private final long mBasebandStats;
        private final long mSlotsUsed;
        private final int mCxmDenials;
        private final int mTxSkipped;
        private final int mRfLoss;
        private final long mNativeClock;
        private final long mLastTxAckTimestamp;
        private int mPowerLevelInDbm;
        private long mCrcErrorCount;
        private long mDecryptErrorCount;
        private long mLastSniffStartTimestamp;
        private long mLastActiveStartTimestamp;
        private final boolean isExtended;

        private BqrVsLsto(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            isExtended = (rawData.length - offset) > BQR_VS_LSTO_LEN;

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mConnState = bqrBuf.get() & 0xFF;
            mBasebandStats = bqrBuf.getInt() & 0xFFFFFFFFL;
            mSlotsUsed = bqrBuf.getInt() & 0xFFFFFFFFL;
            mCxmDenials = bqrBuf.getShort() & 0xFFFF;
            mTxSkipped = bqrBuf.getShort() & 0xFFFF;
            mRfLoss = bqrBuf.getShort() & 0xFFFF;
            mNativeClock = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLastTxAckTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;

            if (isExtended) {
                mPowerLevelInDbm = bqrBuf.get() & 0xFF;
                mCrcErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mDecryptErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastSniffStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastActiveStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            }
        }

        private BqrVsLsto(Parcel in) {
            isExtended = in.readBoolean();
            mConnState = in.readInt();
            mBasebandStats = in.readLong();
            mSlotsUsed = in.readLong();
            mCxmDenials = in.readInt();
            mTxSkipped = in.readInt();
            mRfLoss = in.readInt();
            mNativeClock = in.readLong();
            mLastTxAckTimestamp = in.readLong();
            if (isExtended) {
                mPowerLevelInDbm = in.readInt();
                mCrcErrorCount = in.readLong();
                mDecryptErrorCount = in.readLong();
                mLastSniffStartTimestamp = in.readLong();
                mLastActiveStartTimestamp = in.readLong();
            }
        }

        /**
         * Get the conn state of sco.
         *
         * @return the conn state
         * @hide
         */
        @SystemApi
        public int getConnState() {
            return mConnState;
        }

        /**
         * Get the string of conn state of sco.
         *
         * @param connectionState connection state of sco
         * @return the string of conn state
         * @hide
         */
        @SystemApi
        public static @Nullable String connStateToString(int connectionState) {
            return ConnState.toString(connectionState);
        }

        /**
         * Get the baseband statistics.
         *
         * @return the baseband statistics
         * @hide
         */
        @SystemApi
        public long getBasebandStats() {
            return mBasebandStats;
        }

        /**
         * Get the count of slots allocated for current connection.
         *
         * @return the count of slots allocated for current connection
         * @hide
         */
        @SystemApi
        public long getSlotsUsed() {
            return mSlotsUsed;
        }

        /**
         * Get the count of Coex denials.
         *
         * @return the count of CXM denials
         * @hide
         */
        @SystemApi
        public int getCxmDenials() {
            return mCxmDenials;
        }

        /**
         * Get the count of TX skipped when no poll from remote device.
         *
         * @return the count of TX skipped
         * @hide
         */
        @SystemApi
        public int getTxSkipped() {
            return mTxSkipped;
        }

        /**
         * Get the count of RF loss.
         *
         * @return the count of RF loss
         * @hide
         */
        @SystemApi
        public int getRfLoss() {
            return mRfLoss;
        }

        /**
         * Get the timestamp when issue happened. time_ms: N * 0.3125 ms (1 Bluetooth Clock).
         *
         * @return the timestamp when issue happened
         * @hide
         */
        @SystemApi
        public long getNativeClock() {
            return mNativeClock;
        }

        /**
         * Get the timestamp of last TX ACK. time_ms: N * 0.3125 ms (1 Bluetooth Clock).
         *
         * @return the timestamp of last TX ACK
         * @hide
         */
        @SystemApi
        public long getLastTxAckTimestamp() {
            return mLastTxAckTimestamp;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public boolean isExtended() {
            return isExtended;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getPowerLevelInDbm() {
            return mPowerLevelInDbm;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCount() {
            return mCrcErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getDecryptErrorCount() {
            return mDecryptErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastSniffStartTimestamp() {
            return mLastSniffStartTimestamp;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastActiveStartTimestamp() {
            return mLastActiveStartTimestamp;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Write BqrVsLsto to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeBoolean(isExtended);
            dest.writeInt(mConnState);
            dest.writeLong(mBasebandStats);
            dest.writeLong(mSlotsUsed);
            dest.writeInt(mCxmDenials);
            dest.writeInt(mTxSkipped);
            dest.writeInt(mRfLoss);
            dest.writeLong(mNativeClock);
            dest.writeLong(mLastTxAckTimestamp);
            if (isExtended) {
                dest.writeInt(mPowerLevelInDbm);
                dest.writeLong(mCrcErrorCount);
                dest.writeLong(mDecryptErrorCount);
                dest.writeLong(mLastSniffStartTimestamp);
                dest.writeLong(mLastActiveStartTimestamp);
            }
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrVsLsto> CREATOR =
                new Parcelable.Creator<BqrVsLsto>() {
                    public BqrVsLsto createFromParcel(Parcel in) {
                        return new BqrVsLsto(in);
                    }

                    public BqrVsLsto[] newArray(int size) {
                        return new BqrVsLsto[size];
                    }
                };

        /** BqrVsLsto to String. */
        @Override
        @NonNull
        public String toString() {
            StringBuilder sb = new StringBuilder("  BqrVsLsto: {\n")
                    .append("    mConnState: ").append(connStateToString(getConnState()))
                    .append("(").append(String.format("0x%02X", mConnState)).append(")")
                    .append(", mBasebandStats: ").append(String.format("0x%08X", mBasebandStats))
                    .append(", mSlotsUsed: ").append(mSlotsUsed)
                    .append(", mCxmDenials: ").append(mCxmDenials)
                    .append(", mTxSkipped: ").append(mTxSkipped)
                    .append(", mRfLoss: ").append(mRfLoss)
                    .append(", mNativeClock: ").append(String.format("0x%08X", mNativeClock))
                    .append(", mLastTxAckTimestamp: ")
                    .append(String.format("0x%08X", mLastTxAckTimestamp))
                    .append("\n  }");

            if (isExtended) {
                sb.append(", mPowerLevelInDbm: ").append(mPowerLevelInDbm)
                        .append(", mCrcErrorCount: ").append(mCrcErrorCount)
                        .append(", mDecryptErrorCount: ").append(mDecryptErrorCount)
                        .append(", mLastSniffStartTimestamp: ").append(mLastSniffStartTimestamp)
                        .append(", mLastActiveStartTimestamp: ").append(mLastActiveStartTimestamp)
                        .append("\n  }");
            }

            return sb.toString();
        }
    }

    /**
     * This class provides the System APIs to access the vendor specific part of A2dp choppy event.
     *
     * @hide
     */
    @SystemApi
    public static final class BqrVsA2dpChoppy implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrVsA2dpChoppy.class.getSimpleName();

        // Base length: 4+4+2+2+2+1+1+1 = 17 bytes (through mPowerLevelInDbm)
        // Non-extended base without power level: 4+4+2+2+2+1+1 = 16 bytes
        private static final int BQR_VS_A2DPCHOPPY_LEN = 16;

        private final long mArrivalTime;
        private final long mScheduleTime;
        private final int mGlitchCount;
        private final int mTxCxmDenials;
        private final int mRxCxmDenials;
        private final int mAclTxQueueLength;
        private final int mLinkQuality;
        private int mPowerLevelInDbm;
        private int mA2dpRole;
        private long mCrcErrorCount;
        private long mDecryptErrorCount;
        private long mLastSniffStartTimestamp;
        private long mLastActiveStartTimestamp;
        private long mFlushedA2dpPacketCount;
        private long mSinkJitterBufferOverrunCount;
        private long mSinkJitterUnderrunCount;
        private long mSinkRetransmissionAckCount;
        private final boolean isExtended;

        private BqrVsA2dpChoppy(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            isExtended = (rawData.length - offset) > BQR_VS_A2DPCHOPPY_LEN;

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mArrivalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mScheduleTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mGlitchCount = bqrBuf.getShort() & 0xFFFF;
            mTxCxmDenials = bqrBuf.getShort() & 0xFFFF;
            mRxCxmDenials = bqrBuf.getShort() & 0xFFFF;
            mAclTxQueueLength = bqrBuf.get() & 0xFF;
            mLinkQuality = bqrBuf.get() & 0xFF;

            if (isExtended) {
                mPowerLevelInDbm = bqrBuf.get() & 0xFF;
                mA2dpRole = bqrBuf.get() & 0xFF;
                mCrcErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mDecryptErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastSniffStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastActiveStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
                mFlushedA2dpPacketCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mSinkJitterBufferOverrunCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mSinkJitterUnderrunCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mSinkRetransmissionAckCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            }
        }

        private BqrVsA2dpChoppy(Parcel in) {
            isExtended = in.readBoolean();
            mArrivalTime = in.readLong();
            mScheduleTime = in.readLong();
            mGlitchCount = in.readInt();
            mTxCxmDenials = in.readInt();
            mRxCxmDenials = in.readInt();
            mAclTxQueueLength = in.readInt();
            mLinkQuality = in.readInt();
            if (isExtended) {
                mPowerLevelInDbm = in.readInt();
                mA2dpRole = in.readInt();
                mCrcErrorCount = in.readLong();
                mDecryptErrorCount = in.readLong();
                mLastSniffStartTimestamp = in.readLong();
                mLastActiveStartTimestamp = in.readLong();
                mFlushedA2dpPacketCount = in.readLong();
                mSinkJitterBufferOverrunCount = in.readLong();
                mSinkJitterUnderrunCount = in.readLong();
                mSinkRetransmissionAckCount = in.readLong();
            }
        }

        /**
         * Get the timestamp of a2dp packet arrived. time_ms: N * 0.3125 ms (1 Bluetooth Clock).
         *
         * @return the timestamp of a2dp packet arrived
         * @hide
         */
        @SystemApi
        public long getArrivalTime() {
            return mArrivalTime;
        }

        /**
         * Get the timestamp of a2dp packet scheduled. time_ms: N * 0.3125 ms (1 Bluetooth Clock).
         *
         * @return the timestamp of a2dp packet scheduled
         * @hide
         */
        @SystemApi
        public long getScheduleTime() {
            return mScheduleTime;
        }

        /**
         * Get the a2dp glitch count since the last event.
         *
         * @return the a2dp glitch count
         * @hide
         */
        @SystemApi
        public int getGlitchCount() {
            return mGlitchCount;
        }

        /**
         * Get the count of Coex TX denials.
         *
         * @return the count of Coex TX denials
         * @hide
         */
        @SystemApi
        public int getTxCxmDenials() {
            return mTxCxmDenials;
        }

        /**
         * Get the count of Coex RX denials.
         *
         * @return the count of Coex RX denials
         * @hide
         */
        @SystemApi
        public int getRxCxmDenials() {
            return mRxCxmDenials;
        }

        /**
         * Get the ACL queue length which are pending TX in FW.
         *
         * @return the ACL queue length
         * @hide
         */
        @SystemApi
        public int getAclTxQueueLength() {
            return mAclTxQueueLength;
        }

        /**
         * Get the link quality for the current connection.
         *
         * @return the link quality
         * @hide
         */
        @SystemApi
        public int getLinkQuality() {
            return mLinkQuality;
        }

        /**
         * Get the string of link quality for the current connection.
         *
         * @param linkQuality link quality for the current connection
         * @return the string of link quality
         * @hide
         */
        @SystemApi
        public static @Nullable String linkQualityToString(int linkQuality) {
            LinkQuality q = LinkQuality.fromOrdinal(linkQuality);
            return q.toString();
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public boolean isExtended() {
            return isExtended;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getPowerLevelInDbm() {
            return mPowerLevelInDbm;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getA2dpRole() {
            return mA2dpRole;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCount() {
            return mCrcErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getDecryptErrorCount() {
            return mDecryptErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastSniffStartTimestamp() {
            return mLastSniffStartTimestamp;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastActiveStartTimestamp() {
            return mLastActiveStartTimestamp;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getFlushedA2dpPacketCount() {
            return mFlushedA2dpPacketCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getSinkA2dpJitterBufferOverrunCount() {
            return mSinkJitterBufferOverrunCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getSinkA2dpJitterUnderrunCount() {
            return mSinkJitterUnderrunCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getSinkA2dpReTransmissionAckCount() {
            return mSinkRetransmissionAckCount;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Write BqrVsA2dpChoppy to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeBoolean(isExtended);
            dest.writeLong(mArrivalTime);
            dest.writeLong(mScheduleTime);
            dest.writeInt(mGlitchCount);
            dest.writeInt(mTxCxmDenials);
            dest.writeInt(mRxCxmDenials);
            dest.writeInt(mAclTxQueueLength);
            dest.writeInt(mLinkQuality);
            if (isExtended) {
                dest.writeInt(mPowerLevelInDbm);
                dest.writeInt(mA2dpRole);
                dest.writeLong(mCrcErrorCount);
                dest.writeLong(mDecryptErrorCount);
                dest.writeLong(mLastSniffStartTimestamp);
                dest.writeLong(mLastActiveStartTimestamp);
                dest.writeLong(mFlushedA2dpPacketCount);
                dest.writeLong(mSinkJitterBufferOverrunCount);
                dest.writeLong(mSinkJitterUnderrunCount);
                dest.writeLong(mSinkRetransmissionAckCount);
            }
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrVsA2dpChoppy> CREATOR =
                new Parcelable.Creator<BqrVsA2dpChoppy>() {
                    public BqrVsA2dpChoppy createFromParcel(Parcel in) {
                        return new BqrVsA2dpChoppy(in);
                    }

                    public BqrVsA2dpChoppy[] newArray(int size) {
                        return new BqrVsA2dpChoppy[size];
                    }
                };

        /** BqrVsA2dpChoppy to String. */
        @Override
        @NonNull
        public String toString() {
            StringBuilder sb = new StringBuilder("  BqrVsA2dpChoppy: {\n")
                    .append("    mArrivalTime: ").append(String.format("0x%08X", mArrivalTime))
                    .append(", mScheduleTime: ").append(String.format("0x%08X", mScheduleTime))
                    .append(", mGlitchCount: ").append(mGlitchCount)
                    .append(", mTxCxmDenials: ").append(mTxCxmDenials)
                    .append(", mRxCxmDenials: ").append(mRxCxmDenials)
                    .append(", mAclTxQueueLength: ").append(mAclTxQueueLength)
                    .append(", mLinkQuality: ").append(linkQualityToString(mLinkQuality))
                    .append("(").append(String.format("0x%02X", mLinkQuality)).append(")")
                    .append("\n  }");

            if (isExtended) {
                sb.append(", mPowerLevelInDbm: ").append(mPowerLevelInDbm)
                        .append(", mA2dpRole: ").append(mA2dpRole)
                        .append(", mCrcErrorCount: ").append(mCrcErrorCount)
                        .append(", mDecryptErrorCount: ").append(mDecryptErrorCount)
                        .append(", mLastSniffStartTimestamp: ").append(mLastSniffStartTimestamp)
                        .append(", mLastActiveStartTimestamp: ").append(mLastActiveStartTimestamp)
                        .append(", mFlushedA2dpPacketCount: ").append(mFlushedA2dpPacketCount)
                        .append(", mSinkJitterBufferOverrunCount: ")
                        .append(mSinkJitterBufferOverrunCount)
                        .append(", mSinkJitterUnderrunCount: ").append(mSinkJitterUnderrunCount)
                        .append(", mSinkRetransmissionAckCount: ")
                        .append(mSinkRetransmissionAckCount)
                        .append("\n  }");
            }

            return sb.toString();
        }
    }

    /**
     * This class provides the System APIs to access the vendor specific part of SCO choppy event.
     *
     * @hide
     */
    @SystemApi
    public static final class BqrVsScoChoppy implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrVsScoChoppy.class.getSimpleName();

        // Base length: 2+1+1+1+2+2+2+2+2+2+2+2+2+2+2+2+2 = 33 bytes + 1 power = 34 total
        private static final int BQR_VS_SCOCHOPPY_LEN = 34;

        private final int mGlitchCount;
        private final int mIntervalEsco;
        private final int mWindowEsco;
        private final int mAirFormat;
        private final int mInstanceCount;
        private final int mTxCxmDenials;
        private final int mRxCxmDenials;
        private final int mTxAbortCount;
        private final int mLateDispatch;
        private final int mMicIntrMiss;
        private final int mLpaIntrMiss;
        private final int mSprIntrMiss;
        private final int mPlcFillCount;
        private final int mPlcDiscardCount;
        private final int mMissedInstanceCount;
        private final int mTxRetransmitSlotCount;
        private final int mRxRetransmitSlotCount;
        private final int mGoodRxFrameCount;
        private int mPowerLevelInDbm;
        private long mCrcErrorCount;
        private long mDecryptErrorCount;
        private long mLastSniffStartTimestamp;
        private long mLastActiveStartTimestamp;
        private final boolean isExtended;

        private BqrVsScoChoppy(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            isExtended = (rawData.length - offset) > BQR_VS_SCOCHOPPY_LEN;

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mGlitchCount = bqrBuf.getShort() & 0xFFFF;
            mIntervalEsco = bqrBuf.get() & 0xFF;
            mWindowEsco = bqrBuf.get() & 0xFF;
            mAirFormat = bqrBuf.get() & 0xFF;
            mInstanceCount = bqrBuf.getShort() & 0xFFFF;
            mTxCxmDenials = bqrBuf.getShort() & 0xFFFF;
            mRxCxmDenials = bqrBuf.getShort() & 0xFFFF;
            mTxAbortCount = bqrBuf.getShort() & 0xFFFF;
            mLateDispatch = bqrBuf.getShort() & 0xFFFF;
            mMicIntrMiss = bqrBuf.getShort() & 0xFFFF;
            mLpaIntrMiss = bqrBuf.getShort() & 0xFFFF;
            mSprIntrMiss = bqrBuf.getShort() & 0xFFFF;
            mPlcFillCount = bqrBuf.getShort() & 0xFFFF;
            mPlcDiscardCount = bqrBuf.getShort() & 0xFFFF;

            int missedInstanceCount;
            int txRetransmitSlotCount;
            int rxRetransmitSlotCount;
            int goodRxFrameCount;
            try {
                missedInstanceCount = bqrBuf.getShort() & 0xFFFF;
                txRetransmitSlotCount = bqrBuf.getShort() & 0xFFFF;
                rxRetransmitSlotCount = bqrBuf.getShort() & 0xFFFF;
                goodRxFrameCount = bqrBuf.getShort() & 0xFFFF;
            } catch (BufferUnderflowException e) {
                Log.v(TAG, "some fields are not contained");
                missedInstanceCount = 0;
                txRetransmitSlotCount = 0;
                rxRetransmitSlotCount = 0;
                goodRxFrameCount = 0;
            }
            mMissedInstanceCount = missedInstanceCount;
            mTxRetransmitSlotCount = txRetransmitSlotCount;
            mRxRetransmitSlotCount = rxRetransmitSlotCount;
            mGoodRxFrameCount = goodRxFrameCount;

            if (isExtended) {
                mPowerLevelInDbm = bqrBuf.get() & 0xFF;
                mCrcErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mDecryptErrorCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastSniffStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLastActiveStartTimestamp = bqrBuf.getInt() & 0xFFFFFFFFL;
            }
        }

        private BqrVsScoChoppy(Parcel in) {
            isExtended = in.readBoolean();
            mGlitchCount = in.readInt();
            mIntervalEsco = in.readInt();
            mWindowEsco = in.readInt();
            mAirFormat = in.readInt();
            mInstanceCount = in.readInt();
            mTxCxmDenials = in.readInt();
            mRxCxmDenials = in.readInt();
            mTxAbortCount = in.readInt();
            mLateDispatch = in.readInt();
            mMicIntrMiss = in.readInt();
            mLpaIntrMiss = in.readInt();
            mSprIntrMiss = in.readInt();
            mPlcFillCount = in.readInt();
            mPlcDiscardCount = in.readInt();
            mMissedInstanceCount = in.readInt();
            mTxRetransmitSlotCount = in.readInt();
            mRxRetransmitSlotCount = in.readInt();
            mGoodRxFrameCount = in.readInt();
            if (isExtended) {
                mPowerLevelInDbm = in.readInt();
                mCrcErrorCount = in.readLong();
                mDecryptErrorCount = in.readLong();
                mLastSniffStartTimestamp = in.readLong();
                mLastActiveStartTimestamp = in.readLong();
            }
        }

        /**
         * Get the sco glitch count since the last event.
         *
         * @return the sco glitch count
         * @hide
         */
        @SystemApi
        public int getGlitchCount() {
            return mGlitchCount;
        }

        /**
         * Get ESCO interval in slots. It is the value of Transmission_Interval parameter in
         * Synchronous Connection Complete event.
         *
         * @return ESCO interval in slots
         * @hide
         */
        @SystemApi
        public int getIntervalEsco() {
            return mIntervalEsco;
        }

        /**
         * Get ESCO window in slots. It is the value of Retransmission Window parameter in
         * Synchronous Connection Complete event.
         *
         * @return ESCO window in slots
         * @hide
         */
        @SystemApi
        public int getWindowEsco() {
            return mWindowEsco;
        }

        /**
         * Get the air mode. It is the value of Air Mode parameter in Synchronous Connection
         * Complete event.
         *
         * @return the air mode
         * @hide
         */
        @SystemApi
        public int getAirFormat() {
            return mAirFormat;
        }

        /**
         * Get the string of air mode.
         *
         * @param airFormat the value of Air Mode parameter in Synchronous Connection Complete event
         * @return the string of air mode
         * @hide
         */
        @SystemApi
        public static @Nullable String airFormatToString(int airFormat) {
            AirMode m = AirMode.fromOrdinal(airFormat);
            return m.toString();
        }

        /**
         * Get the xSCO instance count.
         *
         * @return the xSCO instance count
         * @hide
         */
        @SystemApi
        public int getInstanceCount() {
            return mInstanceCount;
        }

        /**
         * Get the count of Coex TX denials.
         *
         * @return the count of Coex TX denials
         * @hide
         */
        @SystemApi
        public int getTxCxmDenials() {
            return mTxCxmDenials;
        }

        /**
         * Get the count of Coex RX denials.
         *
         * @return the count of Coex RX denials
         * @hide
         */
        @SystemApi
        public int getRxCxmDenials() {
            return mRxCxmDenials;
        }

        /**
         * Get the count of sco packets aborted.
         *
         * @return the count of sco packets aborted
         * @hide
         */
        @SystemApi
        public int getTxAbortCount() {
            return mTxAbortCount;
        }

        /**
         * Get the count of sco packets dispatched late.
         *
         * @return the count of sco packets dispatched late
         * @hide
         */
        @SystemApi
        public int getLateDispatch() {
            return mLateDispatch;
        }

        /**
         * Get the count of missed Mic interrupts.
         *
         * @return the count of missed Mic interrupts
         * @hide
         */
        @SystemApi
        public int getMicIntrMiss() {
            return mMicIntrMiss;
        }

        /**
         * Get the count of missed LPA interrupts.
         *
         * @return the count of missed LPA interrupts
         * @hide
         */
        @SystemApi
        public int getLpaIntrMiss() {
            return mLpaIntrMiss;
        }

        /**
         * Get the count of missed Speaker interrupts.
         *
         * @return the count of missed Speaker interrupts
         * @hide
         */
        @SystemApi
        public int getSprIntrMiss() {
            return mSprIntrMiss;
        }

        /**
         * Get the count of packet loss concealment filled.
         *
         * @return the count of packet loss concealment filled
         * @hide
         */
        @SystemApi
        public int getPlcFillCount() {
            return mPlcFillCount;
        }

        /**
         * Get the count of packet loss concealment discarded.
         *
         * @return the count of packet loss concealment discarded
         * @hide
         */
        @SystemApi
        public int getPlcDiscardCount() {
            return mPlcDiscardCount;
        }

        /**
         * Get the count of sco instances missed.
         *
         * @return the count of sco instances missed
         * @hide
         */
        @SystemApi
        public int getMissedInstanceCount() {
            return mMissedInstanceCount;
        }

        /**
         * Get the count of slots for Tx retransmission.
         *
         * @return the count of slots for Tx retransmission
         * @hide
         */
        @SystemApi
        public int getTxRetransmitSlotCount() {
            return mTxRetransmitSlotCount;
        }

        /**
         * Get the count of slots for Rx retransmission.
         *
         * @return the count of slots for Rx retransmission
         * @hide
         */
        @SystemApi
        public int getRxRetransmitSlotCount() {
            return mRxRetransmitSlotCount;
        }

        /**
         * Get the count of Rx good packets
         *
         * @return the count of Rx good packets
         * @hide
         */
        @SystemApi
        public int getGoodRxFrameCount() {
            return mGoodRxFrameCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public boolean isExtended() {
            return isExtended;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getPowerLevelInDbm() {
            return mPowerLevelInDbm;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCount() {
            return mCrcErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getDecryptErrorCount() {
            return mDecryptErrorCount;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastSniffStartTimestamp() {
            return mLastSniffStartTimestamp;
        }

        /**
         * @hide
         */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastActiveStartTimestamp() {
            return mLastActiveStartTimestamp;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Write BqrVsScoChoppy to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeBoolean(isExtended);
            dest.writeInt(mGlitchCount);
            dest.writeInt(mIntervalEsco);
            dest.writeInt(mWindowEsco);
            dest.writeInt(mAirFormat);
            dest.writeInt(mInstanceCount);
            dest.writeInt(mTxCxmDenials);
            dest.writeInt(mRxCxmDenials);
            dest.writeInt(mTxAbortCount);
            dest.writeInt(mLateDispatch);
            dest.writeInt(mMicIntrMiss);
            dest.writeInt(mLpaIntrMiss);
            dest.writeInt(mSprIntrMiss);
            dest.writeInt(mPlcFillCount);
            dest.writeInt(mPlcDiscardCount);
            dest.writeInt(mMissedInstanceCount);
            dest.writeInt(mTxRetransmitSlotCount);
            dest.writeInt(mRxRetransmitSlotCount);
            dest.writeInt(mGoodRxFrameCount);
            if (isExtended) {
                dest.writeInt(mPowerLevelInDbm);
                dest.writeLong(mCrcErrorCount);
                dest.writeLong(mDecryptErrorCount);
                dest.writeLong(mLastSniffStartTimestamp);
                dest.writeLong(mLastActiveStartTimestamp);
            }
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrVsScoChoppy> CREATOR =
                new Parcelable.Creator<BqrVsScoChoppy>() {
                    public BqrVsScoChoppy createFromParcel(Parcel in) {
                        return new BqrVsScoChoppy(in);
                    }

                    public BqrVsScoChoppy[] newArray(int size) {
                        return new BqrVsScoChoppy[size];
                    }
                };

        /** BqrVsScoChoppy to String. */
        @Override
        @NonNull
        public String toString() {
            StringBuilder sb = new StringBuilder("  BqrVsScoChoppy: {\n")
                    .append("    mGlitchCount: ").append(mGlitchCount)
                    .append(", mIntervalEsco: ").append(mIntervalEsco)
                    .append(", mWindowEsco: ").append(mWindowEsco)
                    .append(", mAirFormat: ").append(airFormatToString(mAirFormat))
                    .append("(").append(String.format("0x%02X", mAirFormat)).append(")")
                    .append(", mInstanceCount: ").append(mInstanceCount)
                    .append(", mTxCxmDenials: ").append(mTxCxmDenials)
                    .append(", mRxCxmDenials: ").append(mRxCxmDenials)
                    .append(", mTxAbortCount: ").append(mTxAbortCount)
                    .append(",\n")
                    .append("    mLateDispatch: ").append(mLateDispatch)
                    .append(", mMicIntrMiss: ").append(mMicIntrMiss)
                    .append(", mLpaIntrMiss: ").append(mLpaIntrMiss)
                    .append(", mSprIntrMiss: ").append(mSprIntrMiss)
                    .append(", mPlcFillCount: ").append(mPlcFillCount)
                    .append(", mPlcDiscardCount: ").append(mPlcDiscardCount)
                    .append(", mMissedInstanceCount: ").append(mMissedInstanceCount)
                    .append(", mTxRetransmitSlotCount: ").append(mTxRetransmitSlotCount)
                    .append(",\n")
                    .append("    mRxRetransmitSlotCount: ").append(mRxRetransmitSlotCount)
                    .append(", mGoodRxFrameCount: ").append(mGoodRxFrameCount)
                    .append("\n  }");

            if (isExtended) {
                sb.append(", mPowerLevelInDbm: ").append(mPowerLevelInDbm)
                        .append(", mCrcErrorCount: ").append(mCrcErrorCount)
                        .append(", mDecryptErrorCount: ").append(mDecryptErrorCount)
                        .append(", mLastSniffStartTimestamp: ").append(mLastSniffStartTimestamp)
                        .append(", mLastActiveStartTimestamp: ").append(mLastActiveStartTimestamp)
                        .append("\n  }");
            }

            return sb.toString();
        }
    }

    /**
     * This class provides the System APIs to access the Connect fail event.
     *
     * @hide
     */
    @SystemApi
    public static final class BqrConnectFail implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrConnectFail.class.getSimpleName();

        /**
         * Connect Fail reason: No error.
         *
         * @hide
         */
        @SystemApi public static final int CONNECT_FAIL_ID_NO_ERROR = 0x00;

        /**
         * Connect Fail reason: Page timeout.
         *
         * @hide
         */
        @SystemApi public static final int CONNECT_FAIL_ID_PAGE_TIMEOUT = 0x04;

        /**
         * Connect Fail reason: Connection timeout.
         *
         * @hide
         */
        @SystemApi public static final int CONNECT_FAIL_ID_CONNECTION_TIMEOUT = 0x08;

        /**
         * Connect Fail reason: ACL already exists.
         *
         * @hide
         */
        @SystemApi public static final int CONNECT_FAIL_ID_ACL_ALREADY_EXIST = 0x0b;

        /**
         * Connect Fail reason: Controller busy.
         *
         * @hide
         */
        @SystemApi public static final int CONNECT_FAIL_ID_CONTROLLER_BUSY = 0x3a;

        /** @hide */
        @Retention(RetentionPolicy.SOURCE)
        @IntDef(
                prefix = {"CONNECT_FAIL_ID"},
                value = {
                    CONNECT_FAIL_ID_NO_ERROR,
                    CONNECT_FAIL_ID_PAGE_TIMEOUT,
                    CONNECT_FAIL_ID_CONNECTION_TIMEOUT,
                    CONNECT_FAIL_ID_ACL_ALREADY_EXIST,
                    CONNECT_FAIL_ID_CONTROLLER_BUSY,
                })
        public @interface ConnectFailId {}

        private final int mFailReason;

        private BqrConnectFail(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mFailReason = bqrBuf.get() & 0xFF;
        }

        private BqrConnectFail(Parcel in) {
            mFailReason = in.readInt();
        }

        /**
         * Get the fail reason.
         *
         * @return the fail reason
         * @hide
         */
        @SystemApi
        @ConnectFailId
        public int getFailReason() {
            return mFailReason;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Write BqrConnectFail to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeInt(mFailReason);
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrConnectFail> CREATOR =
                new Parcelable.Creator<BqrConnectFail>() {
                    public BqrConnectFail createFromParcel(Parcel in) {
                        return new BqrConnectFail(in);
                    }

                    public BqrConnectFail[] newArray(int size) {
                        return new BqrConnectFail[size];
                    }
                };

        /**
         * Get the string of the Connect Fail ID.
         *
         * @param id the connect fail reason
         * @return the string of the id
         * @hide
         */
        @SystemApi
        public static @NonNull String connectFailIdToString(@ConnectFailId int id) {
            switch (id) {
                case CONNECT_FAIL_ID_NO_ERROR:
                    return "No error";
                case CONNECT_FAIL_ID_PAGE_TIMEOUT:
                    return "Page Timeout";
                case CONNECT_FAIL_ID_CONNECTION_TIMEOUT:
                    return "Connection Timeout";
                case CONNECT_FAIL_ID_ACL_ALREADY_EXIST:
                    return "ACL already exists";
                case CONNECT_FAIL_ID_CONTROLLER_BUSY:
                    return "Controller busy";
                default:
                    return "INVALID";
            }
        }

        /** BqrConnectFail to String. */
        @Override
        @NonNull
        public String toString() {
            String str;
            str =
                    "  BqrConnectFail: {\n"
                            + "    mFailReason: "
                            + connectFailIdToString(mFailReason)
                            + " ("
                            + String.format("0x%02X", mFailReason)
                            + ")"
                            + "\n  }";

            return str;
        }
    }

    /**
     * This class provides APIs to access the Energy Monitoring events from the Bluetooth Quality
     * Report. It includes detailed information about the energy consumption of various Bluetooth
     * operations, such as transmit and receive times for both BR/EDR and LE connections, as well as
     * time spent in different power states.
     *
     * @hide
     */
    @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
    @SystemApi
    public static final class BqrEnergyMonitor implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrEnergyMonitor.class.getSimpleName();

        private final int mAvgCurrentConsume;
        private final long mIdleTotalTime;
        private final long mIdleStateEnterCount;
        private final long mActiveTotalTime;
        private final long mActiveStateEnterCount;
        private final long mBredrTxTotalTime;
        private final long mBredrTxStateEnterCount;
        private final int mBredrTxAvgPowerLevel;
        private final long mBredrRxTotalTime;
        private final long mBredrRxStateEnterCount;
        private final long mLeTxTotalTime;
        private final long mLeTxStateEnterCount;
        private final int mLeTxAvgPowerLevel;
        private final long mLeRxTotalTime;
        private final long mLeRxStateEnterCount;
        private final long mReportTotalTime;
        private final long mRxActiveOneChainTime;
        private final long mRxActiveTwoChainTime;
        private final long mTxiPaActiveOneChainTime;
        private final long mTxiPaActiveTwoChainTime;
        private final long mTxePaActiveOneChainTime;
        private final long mTxePaActiveTwoChainTime;
        // v7 additional fields
        private final long mBrederRxActiveScanTotalTime;
        private final long mLeRxActiveScanTotalTime;

        private BqrEnergyMonitor(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(
                        TAG + ": BQR EnergyMonitor raw data length is abnormal.");
            }

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mAvgCurrentConsume = bqrBuf.getShort() & 0xFFFF;
            mIdleTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mIdleStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mActiveTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mActiveStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBredrTxTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBredrTxStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBredrTxAvgPowerLevel = bqrBuf.get() & 0xFF;
            mBredrRxTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBredrRxStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLeTxTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLeTxStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLeTxAvgPowerLevel = bqrBuf.get() & 0xFF;
            mLeRxTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mLeRxStateEnterCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mReportTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRxActiveOneChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRxActiveTwoChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxiPaActiveOneChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxiPaActiveTwoChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxePaActiveOneChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxePaActiveTwoChainTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            // Parse v7 fields if present (8 more bytes available)
            if (bqrBuf.remaining() >= 8) {
                mBrederRxActiveScanTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
                mLeRxActiveScanTotalTime = bqrBuf.getInt() & 0xFFFFFFFFL;
            } else {
                // v6 - initialize v7 fields to 0
                mBrederRxActiveScanTotalTime = 0;
                mLeRxActiveScanTotalTime = 0;
}
        }

        private BqrEnergyMonitor(Parcel in) {
            mAvgCurrentConsume = in.readInt();
            mIdleTotalTime = in.readLong();
            mIdleStateEnterCount = in.readLong();
            mActiveTotalTime = in.readLong();
            mActiveStateEnterCount = in.readLong();
            mBredrTxTotalTime = in.readLong();
            mBredrTxStateEnterCount = in.readLong();
            mBredrTxAvgPowerLevel = in.readInt();
            mBredrRxTotalTime = in.readLong();
            mBredrRxStateEnterCount = in.readLong();
            mLeTxTotalTime = in.readLong();
            mLeTxStateEnterCount = in.readLong();
            mLeTxAvgPowerLevel = in.readInt();
            mLeRxTotalTime = in.readLong();
            mLeRxStateEnterCount = in.readLong();
            mReportTotalTime = in.readLong();
            mRxActiveOneChainTime = in.readLong();
            mRxActiveTwoChainTime = in.readLong();
            mTxiPaActiveOneChainTime = in.readLong();
            mTxiPaActiveTwoChainTime = in.readLong();
            mTxePaActiveOneChainTime = in.readLong();
            mTxePaActiveTwoChainTime = in.readLong();
            // v7 additional fields
            mBrederRxActiveScanTotalTime = in.readLong();
            mLeRxActiveScanTotalTime = in.readLong();
        }

        /**
         * Gets the average current consumption of all activities consumed by the controller in
         * microamps.
         *
         * @return the average current consumption in microamps
         * @hide
         */
        @SystemApi
        public int getAverageCurrentConsumptionMicroamps() {
            return mAvgCurrentConsume;
        }

        /**
         * Gets the total time the controller has spent in the idle state (low power states, sleep)
         * in milliseconds.
         *
         * @return the total time in the idle state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getIdleStateTotalTimeMillis() {
            return mIdleTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the idle state.
         *
         * @return the number of times the controller has entered the idle state
         * @hide
         */
        @SystemApi
        public long getIdleStateEnterCount() {
            return mIdleStateEnterCount;
        }

        /**
         * Gets the total time the controller has spent in the active state (inquiring, paging,
         * ACL/SCO/eSCO/BIS/CIS traffic, processing any task) in milliseconds.
         *
         * @return the total time in the active state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getActiveStateTotalTimeMillis() {
            return mActiveTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the active state.
         *
         * @return the number of times the controller has entered the active state
         * @hide
         */
        @SystemApi
        public long getActiveStateEnterCount() {
            return mActiveStateEnterCount;
        }

        /**
         * Gets the total time the controller has spent transmitting BR/EDR data (ACL/SCO/eSCO
         * traffic) in milliseconds.
         *
         * @return the total time spent in the BR/EDR transmit state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getBredrTxTotalTimeMillis() {
            return mBredrTxTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the BR/EDR transmit state.
         *
         * @return the number of times the controller has entered the BR/EDR transmit state
         * @hide
         */
        @SystemApi
        public long getBredrTxStateEnterCount() {
            return mBredrTxStateEnterCount;
        }

        /**
         * Gets the average transmit power level of all BR/EDR links in dBm.
         *
         * @return the average transmit power level of all BR/EDR links in dBm
         * @hide
         */
        @SystemApi
        public int getBredrAverageTxPowerLeveldBm() {
            return mBredrTxAvgPowerLevel;
        }

        /**
         * Gets the total time the controller has spent receiving BR/EDR data (ACL/SCO/eSCO traffic)
         * in milliseconds.
         *
         * @return the total time spent in the BR/EDR receive state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getBredrRxTotalTimeMillis() {
            return mBredrRxTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the BR/EDR receive state.
         *
         * @return the number of times the controller has entered the BR/EDR receive state
         * @hide
         */
        @SystemApi
        public long getBredrRxStateEnterCount() {
            return mBredrRxStateEnterCount;
        }

        /**
         * Gets the total time the controller has spent transmitting LE data (ACL/BIS/CIS or LE
         * advertising traffic) in milliseconds.
         *
         * @return the total time spent in the LE transmit state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getLeTsTotalTimeMillis() {
            return mLeTxTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the LE transmit state.
         *
         * @return the number of times the controller has entered the LE transmit state
         * @hide
         */
        @SystemApi
        public long getLeTxStateEnterCount() {
            return mLeTxStateEnterCount;
        }

        /**
         * Gets the average transmit power level of all LE links in dBm.
         *
         * @return the average transmit power level of all LE links in dBm
         * @hide
         */
        @SystemApi
        public int getLeAverageTxPowerLeveldBm() {
            return mLeTxAvgPowerLevel;
        }

        /**
         * Gets the total time the controller has spent receiving LE data (ACL/BIS/CIS or LE
         * scanning traffic) in milliseconds.
         *
         * @return the total time spent in the LE receive state in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getLeRxTotalTimeMillis() {
            return mLeRxTotalTime;
        }

        /**
         * Gets the number of times the controller has entered the LE receive state.
         *
         * @return the number of times the controller has entered the LE receive state
         * @hide
         */
        @SystemApi
        public long getLeRxStateEnterCount() {
            return mLeRxStateEnterCount;
        }

        /**
         * Gets the total time duration over which power-related information has been collected in
         * milliseconds.
         *
         * @return the total time duration for power data collection in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getPowerDataTotalTimeMillis() {
            return mReportTotalTime;
        }

        /**
         * Gets the time duration of the receiver being active with one antenna chain in
         * milliseconds.
         *
         * @return the time duration of single-chain receiver activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getRxSingleChainActiveDurationMillis() {
            return mRxActiveOneChainTime;
        }

        /**
         * Gets the time duration of the receiver being active with two antenna chains in
         * milliseconds.
         *
         * @return the time duration of dual-chain receiver activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getRxDualChainActiveDurationMillis() {
            return mRxActiveTwoChainTime;
        }

        /**
         * Gets the time duration of the internal transmitter being active with one antenna chain in
         * milliseconds.
         *
         * @return the time duration of single-chain internal transmitter activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getTxInternalPaSingleChainActiveDurationMillis() {
            return mTxiPaActiveOneChainTime;
        }

        /**
         * Gets the time duration of the internal transmitter being active with two antenna chains
         * in milliseconds.
         *
         * @return the time duration of dual-chain internal transmitter activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getTxInternalPaDualChainActiveDurationMillis() {
            return mTxiPaActiveTwoChainTime;
        }

        /**
         * Gets the time duration of the external transmitter being active with one antenna chain in
         * milliseconds.
         *
         * @return the time duration of single-chain external transmitter activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getTxExternalPaSingleChainActiveDurationMillis() {
            return mTxePaActiveOneChainTime;
        }

        /**
         * Gets the time duration of the external transmitter being active with two antenna chains
         * in milliseconds.
         *
         * @return the time duration of dual-chain external transmitter activity in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getTxExternalPaDualChainActiveDurationMillis() {
            return mTxePaActiveTwoChainTime;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Gets the total time duration on BR/EDR scan RX active time in milliseconds.
         *
         * @return the BR/EDR scan RX active time in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getBredrRxActiveScanTotalTimeMillis() {
            return mBrederRxActiveScanTotalTime;
        }

        /**
         * Gets the total time duration on LE scan RX active time in milliseconds.
         *
         * @return the LE scan RX active time in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getLeRxActiveScanTotalTimeMillis() {
            return mLeRxActiveScanTotalTime;
        }


        /**
         * Write BqrEnergyMonitor to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeInt(mAvgCurrentConsume);
            dest.writeLong(mIdleTotalTime);
            dest.writeLong(mIdleStateEnterCount);
            dest.writeLong(mActiveTotalTime);
            dest.writeLong(mActiveStateEnterCount);
            dest.writeLong(mBredrTxTotalTime);
            dest.writeLong(mBredrTxStateEnterCount);
            dest.writeInt(mBredrTxAvgPowerLevel);
            dest.writeLong(mBredrRxTotalTime);
            dest.writeLong(mBredrRxStateEnterCount);
            dest.writeLong(mLeTxTotalTime);
            dest.writeLong(mLeTxStateEnterCount);
            dest.writeInt(mLeTxAvgPowerLevel);
            dest.writeLong(mLeRxTotalTime);
            dest.writeLong(mLeRxStateEnterCount);
            dest.writeLong(mReportTotalTime);
            dest.writeLong(mRxActiveOneChainTime);
            dest.writeLong(mRxActiveTwoChainTime);
            dest.writeLong(mTxiPaActiveOneChainTime);
            dest.writeLong(mTxiPaActiveTwoChainTime);
            dest.writeLong(mTxePaActiveOneChainTime);
            dest.writeLong(mTxePaActiveTwoChainTime);
            // v7 additional fields
            dest.writeLong(mBrederRxActiveScanTotalTime);
            dest.writeLong(mLeRxActiveScanTotalTime);
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrEnergyMonitor> CREATOR =
                new Parcelable.Creator<BqrEnergyMonitor>() {
                    public BqrEnergyMonitor createFromParcel(Parcel in) {
                        return new BqrEnergyMonitor(in);
                    }

                    public BqrEnergyMonitor[] newArray(int size) {
                        return new BqrEnergyMonitor[size];
                    }
                };

        /** BqrVsLsto to String. */
        @Override
        @NonNull
        public String toString() {
            String str = "  BqrEnergyMonitor: {\n"
                    + "    AvgCurrentConsume: "
                    + mAvgCurrentConsume
                    + ", mIdleTotalTime: "
                    + mIdleTotalTime
                    + ", mIdleStateEnterCount: "
                    + mIdleStateEnterCount
                    + ", mActiveTotalTime: "
                    + mActiveTotalTime
                    + ", mActiveStateEnterCount: "
                    + mActiveStateEnterCount
                    + ",\n"
                    + "    mBredrTxTotalTime: "
                    + mBredrTxTotalTime
                    + ", mBredrTxStateEnterCount: "
                    + mBredrTxStateEnterCount
                    + ", mBredrTxAvgPowerLevel: "
                    + mBredrTxAvgPowerLevel
                    + ", mBredrRxTotalTime: "
                    + mBredrRxTotalTime
                    + ", mBredrRxStateEnterCount: "
                    + mBredrRxStateEnterCount
                    + ", mLeTxTotalTime: "
                    + mLeTxTotalTime
                    + ", mLeTxStateEnterCount: "
                    + mLeTxStateEnterCount
                    + ", mLeTxAvgPowerLevel: "
                    + mLeTxAvgPowerLevel
                    + ", mLeRxTotalTime: "
                    + mLeRxTotalTime
                    + ", mLeRxStateEnterCount: "
                    + mLeRxStateEnterCount
                    + ", mReportTotalTime: "
                    + mReportTotalTime
                    + ", mRxActiveOneChainTime: "
                    + mRxActiveOneChainTime
                    + ", mRxActiveTwoChainTime: "
                    + mRxActiveTwoChainTime
                    + ", mTxiPaActiveOneChainTime: "
                    + mTxiPaActiveOneChainTime
                    + ", mTxiPaActiveTwoChainTime: "
                    + mTxiPaActiveTwoChainTime
                    + ", mTxePaActiveOneChainTime: "
                    + mTxePaActiveOneChainTime
                    + ", mTxePaActiveTwoChainTime: "
                    + mTxePaActiveTwoChainTime;

            // Only include v7 fields if they have non-zero values (indicating v7 format)
            if (true) {  // this needs to be replaced by a check for v7
                str = str
                        + "    mBrederRxActiveScanTotalTime: "
                        + mBrederRxActiveScanTotalTime
                        + ", mLeRxActiveScanTotalTime: "
                        + mLeRxActiveScanTotalTime;
            }

            return str + "\n  }";
        }
    }

    /**
     * This class provides APIs to access RF statistics events from the Bluetooth Quality Report. It
     * includes detailed information about received signal strength (RSSI) across different antenna
     * chains, transmit power levels, and packet counts for various transmission and reception
     * scenarios. This data can be used to analyze RF performance and identify potential issues in
     * Bluetooth connections.
     *
     * @hide
     */
    @FlaggedApi(Flags.FLAG_SUPPORT_BLUETOOTH_QUALITY_REPORT_V6)
    @SystemApi
    public static final class BqrRfStats implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + "." + BqrRfStats.class.getSimpleName();

        private final int mExtensionInfo;
        private final long mReportTimePeriod;
        private final long mTxPoweriPaBf;
        private final long mTxPowerePaBf;
        private final long mTxPoweriPaDiv;
        private final long mTxPowerePaDiv;
        private final long mRssiChainOver50;
        private final long mRssiChain50To55;
        private final long mRssiChain55To60;
        private final long mRssiChain60To65;
        private final long mRssiChain65To70;
        private final long mRssiChain70To75;
        private final long mRssiChain75To80;
        private final long mRssiChain80To85;
        private final long mRssiChain85To90;
        private final long mRssiChainUnder90;
        private final long mRssiDeltaUnder2;
        private final long mRssiDelta2To5;
        private final long mRssiDelta5To8;
        private final long mRssiDelta8To11;
        private final long mRssiDeltaOver11;

        // v7 fields
        private final long mAntennaSwitchCount;
        private final long mRetxiPaBf;
        private final long mRetxePaBf;
        private final long mRetxiPaDiv;
        private final long mRetxePaDiv;
        private final int mChannelCountVeryBad;
        private final int mChannelCountBad;
        private final int mChannelCountOk;
        private final int mChannelCountGood;
        private final long mTxBufferQueueCount;

        private BqrRfStats(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(
                        TAG + ": BQR RF Stats raw data length is abnormal.");
            }

            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mExtensionInfo = bqrBuf.get() & 0xFF;
            mReportTimePeriod = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxPoweriPaBf = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxPowerePaBf = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxPoweriPaDiv = bqrBuf.getInt() & 0xFFFFFFFFL;
            mTxPowerePaDiv = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChainOver50 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain50To55 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain55To60 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain60To65 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain65To70 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain70To75 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain75To80 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain80To85 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChain85To90 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiChainUnder90 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiDeltaUnder2 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiDelta2To5 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiDelta5To8 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiDelta8To11 = bqrBuf.getInt() & 0xFFFFFFFFL;
            mRssiDeltaOver11 = bqrBuf.getInt() & 0xFFFFFFFFL;

            // Parse v7 fields if present (28 more bytes)
            if (bqrBuf.remaining() >= 28) {
                mAntennaSwitchCount = bqrBuf.getInt() & 0xFFFFFFFFL;
                mRetxiPaBf = bqrBuf.getInt() & 0xFFFFFFFFL;
                mRetxePaBf = bqrBuf.getInt() & 0xFFFFFFFFL;
                mRetxiPaDiv = bqrBuf.getInt() & 0xFFFFFFFFL;
                mRetxePaDiv = bqrBuf.getInt() & 0xFFFFFFFFL;
                mChannelCountVeryBad = bqrBuf.get() & 0xFF;
                mChannelCountBad = bqrBuf.get() & 0xFF;
                mChannelCountOk = bqrBuf.get() & 0xFF;
                mChannelCountGood = bqrBuf.get() & 0xFF;
                mTxBufferQueueCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            } else {
                // v6 - initialize v7 fields to 0
                mAntennaSwitchCount = 0;
                mRetxiPaBf = 0;
                mRetxePaBf = 0;
                mRetxiPaDiv = 0;
                mRetxePaDiv = 0;
                mChannelCountVeryBad = 0;
                mChannelCountBad = 0;
                mChannelCountOk = 0;
                mChannelCountGood = 0;
                mTxBufferQueueCount = 0;
            }
        }

        private BqrRfStats(Parcel in) {
            mExtensionInfo = in.readInt();
            mReportTimePeriod = in.readLong();
            mTxPoweriPaBf = in.readLong();
            mTxPowerePaBf = in.readLong();
            mTxPoweriPaDiv = in.readLong();
            mTxPowerePaDiv = in.readLong();
            mRssiChainOver50 = in.readLong();
            mRssiChain50To55 = in.readLong();
            mRssiChain55To60 = in.readLong();
            mRssiChain60To65 = in.readLong();
            mRssiChain65To70 = in.readLong();
            mRssiChain70To75 = in.readLong();
            mRssiChain75To80 = in.readLong();
            mRssiChain80To85 = in.readLong();
            mRssiChain85To90 = in.readLong();
            mRssiChainUnder90 = in.readLong();
            mRssiDeltaUnder2 = in.readLong();
            mRssiDelta2To5 = in.readLong();
            mRssiDelta5To8 = in.readLong();
            mRssiDelta8To11 = in.readLong();
            mRssiDeltaOver11 = in.readLong();

             // v7 fields
            mAntennaSwitchCount = in.readLong();
            mRetxiPaBf = in.readLong();
            mRetxePaBf = in.readLong();
            mRetxiPaDiv = in.readLong();
            mRetxePaDiv = in.readLong();
            mChannelCountVeryBad = in.readInt();
            mChannelCountBad = in.readInt();
            mChannelCountOk = in.readInt();
            mChannelCountGood = in.readInt();
            mTxBufferQueueCount = in.readLong();
        }

        /**
         * Gets the extension Info for the RF stats event.
         *
         * @return the extension information for the RF stats event
         * @hide
         */
        @SystemApi
        public int getExtensionInfo() {
            return mExtensionInfo;
        }

        /**
         * Gets the time duration over which performance information has been collected in
         * milliseconds.
         *
         * @return the time duration for performance data collection in milliseconds
         * @hide
         */
        @SystemApi
        @DurationMillisLong
        public long getPerformanceDurationMillis() {
            return mReportTimePeriod;
        }

        /**
         * Gets the packet count for transmissions using internal PA (iPA) beamforming.
         *
         * @return the packet count for iPA beamforming transmissions
         * @hide
         */
        @SystemApi
        public long getTxPowerInternalPaBeamformingCount() {
            return mTxPoweriPaBf;
        }

        /**
         * Gets the packet count for transmissions using external PA (ePA) beamforming.
         *
         * @return the packet count for ePA beamforming transmissions
         * @hide
         */
        @SystemApi
        public long getTxPowerExternalPaBeamformingCount() {
            return mTxPowerePaBf;
        }

        /**
         * Gets the packet count for transmissions using internal PA (iPA) diversity.
         *
         * @return the packet count for iPA diversity transmissions
         * @hide
         */
        @SystemApi
        public long getTxPowerInternalPaDiversityCount() {
            return mTxPoweriPaDiv;
        }

        /**
         * Gets the packet count for transmissions using external PA (ePA) diversity.
         *
         * @return the packet count for ePA diversity transmissions
         * @hide
         */
        @SystemApi
        public long getTxPowerExternalPaDiversityCount() {
            return mTxPowerePaDiv;
        }

        /**
         * Gets the packet count for received signals with an RSSI (Received Signal Strength
         * Indicator) greater than -50 dBm on any antenna chain.
         *
         * @return the packet count for RSSI stronger than -50 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiAboveMinus50dBm() {
            return mRssiChainOver50;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -50 dBm and -55 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -50 dBm and -55 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi50To55dBm() {
            return mRssiChain50To55;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -55 dBm and -60 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -55 dBm and -60 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi55To60dBm() {
            return mRssiChain55To60;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -60 dBm and -65 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -60 dBm and -65 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi60To65dBm() {
            return mRssiChain60To65;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -65 dBm and -70 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -65 dBm and -70 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi65To70dBm() {
            return mRssiChain65To70;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -70 dBm and -75 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -70 dBm and -75 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi70To75dBm() {
            return mRssiChain70To75;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -75 dBm and -80 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -75 dBm and -80 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi75To80dBm() {
            return mRssiChain75To80;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -80 dBm and -85 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -80 dBm and -85 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi80To85dBm() {
            return mRssiChain80To85;
        }

        /**
         * Gets the packet count for received signals with an RSSI between -85 dBm and -90 dBm on
         * any antenna chain.
         *
         * @return the packet count for RSSI between -85 dBm and -90 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssi85To90dBm() {
            return mRssiChain85To90;
        }

        /**
         * Gets the packet count for received signals with an RSSI (Received Signal Strength
         * Indicator) weaker than -90 dBm on any antenna chain.
         *
         * @return the packet count for RSSI weaker than -90 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiBelowMinus90dBm() {
            return mRssiChainUnder90;
        }

        /**
         * Gets the packet count where the difference in RSSI between antenna chains is less than 2
         * dBm.
         *
         * @return the packet count for RSSI delta less than 2 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiDeltaBelow2dBm() {
            return mRssiDeltaUnder2;
        }

        /**
         * Gets the packet count where the difference in RSSI between antenna chains is between 2
         * dBm and 5 dBm.
         *
         * @return the packet count for RSSI delta between 2 dBm and 5 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiDelta2To5dBm() {
            return mRssiDelta2To5;
        }

        /**
         * Gets the packet count where the difference in RSSI between antenna chains is between 5
         * dBm and 8 dBm.
         *
         * @return the packet count for RSSI delta between 5 dBm and 8 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiDelta5To8dBm() {
            return mRssiDelta5To8;
        }

        /**
         * Gets the packet count where the difference in RSSI between antenna chains is greater than
         * 11 dBm.
         *
         * @return the packet count for RSSI delta greater than 11 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiDelta8To11dBm() {
            return mRssiDelta8To11;
        }

        /**
         * Get the Packet counter of RSSI delta are larger than 11 dBm
         *
         * @return the packet counter of RSSI delta are larger than 11 dBm
         * @hide
         */
        @SystemApi
        public long getPacketsWithRssiDeltaAbove11dBm() {
            return mRssiDeltaOver11;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        /** Get antenna switch count.
         *  @hide
        */
        @SystemApi
        public long getAntennaSwitchCount() {
            return mAntennaSwitchCount;
        }

        /** Get retransmission count for iPA BF.
         *
         *  @hide
         */
        @SystemApi
        public long getRetxiPaBf() {
            return mRetxiPaBf;
        }

        /** Get retransmission count for ePA BF.
         *  @hide
         *
         * */
        @SystemApi
        public long getRetxePaBf() {
            return mRetxePaBf;
        }

        /** Get retransmission count for iPA Div.
         *
         *  @hide
        */
        @SystemApi
        public long getRetxiPaDiv() {
            return mRetxiPaDiv;
        }

        /** Get retransmission count for ePA Div.
         *
         *  @hide
        */
        @SystemApi
        public long getRetxePaDiv() {
            return mRetxePaDiv;
        }

        /** Get channel count with very bad quality.
         *  @hide*/
        @SystemApi
        public int getChannelCountVeryBad() {
            return mChannelCountVeryBad;
        }

        /** Get channel count with bad quality.
         *  @hide */
        @SystemApi
        public int getChannelCountBad() {
            return mChannelCountBad;
        }

        /** Get channel count with ok quality.
         *  @hide*/
        @SystemApi
        public int getChannelCountOk() {
            return mChannelCountOk;
        }

        /** Get channel count with good quality.
         *  @hide*/
        @SystemApi
        public int getChannelCountGood() {
            return mChannelCountGood;
        }

        /** Get TX buffer queue count.
         *  @hide*/
        @SystemApi
        public long getTxBufferQueueCount() {
            return mTxBufferQueueCount;
        }

        /**
         * Write BqrRfStats to parcel.
         *
         * @hide
         */
        @SystemApi
        @Override
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeInt(mExtensionInfo);
            dest.writeLong(mReportTimePeriod);
            dest.writeLong(mTxPoweriPaBf);
            dest.writeLong(mTxPowerePaBf);
            dest.writeLong(mTxPoweriPaDiv);
            dest.writeLong(mTxPowerePaDiv);
            dest.writeLong(mRssiChainOver50);
            dest.writeLong(mRssiChain50To55);
            dest.writeLong(mRssiChain55To60);
            dest.writeLong(mRssiChain60To65);
            dest.writeLong(mRssiChain65To70);
            dest.writeLong(mRssiChain70To75);
            dest.writeLong(mRssiChain75To80);
            dest.writeLong(mRssiChain80To85);
            dest.writeLong(mRssiChain85To90);
            dest.writeLong(mRssiChainUnder90);
            dest.writeLong(mRssiDeltaUnder2);
            dest.writeLong(mRssiDelta2To5);
            dest.writeLong(mRssiDelta5To8);
            dest.writeLong(mRssiDelta8To11);
            dest.writeLong(mRssiDeltaOver11);
            // v7 fields
            dest.writeLong(mAntennaSwitchCount);
            dest.writeLong(mRetxiPaBf);
            dest.writeLong(mRetxePaBf);
            dest.writeLong(mRetxiPaDiv);
            dest.writeLong(mRetxePaDiv);
            dest.writeInt(mChannelCountVeryBad);
            dest.writeInt(mChannelCountBad);
            dest.writeInt(mChannelCountOk);
            dest.writeInt(mChannelCountGood);
            dest.writeLong(mTxBufferQueueCount);
        }

        /** @hide */
        @SystemApi
        public static final @NonNull Parcelable.Creator<BqrRfStats> CREATOR =
                new Parcelable.Creator<BqrRfStats>() {
                    public BqrRfStats createFromParcel(Parcel in) {
                        return new BqrRfStats(in);
                    }

                    public BqrRfStats[] newArray(int size) {
                        return new BqrRfStats[size];
                    }
                };

        /** BqrVsLsto to String. */
        @Override
        @NonNull
        public String toString() {
            String str = "  BqrRfStats: {\n"
                    + "    mExtensionInfo: "
                    + mExtensionInfo
                    + ", mReportTimePeriod: "
                    + mReportTimePeriod
                    + ", mTxPoweriPaBf: "
                    + mTxPoweriPaBf
                    + ", mTxPowerePaBf: "
                    + mTxPowerePaBf
                    + ", mTxPoweriPaDiv: "
                    + mTxPoweriPaDiv
                    + ", mTxPowerePaDiv: "
                    + mTxPowerePaDiv
                    + ",\n"
                    + "    mRssiChainOver50: "
                    + mRssiChainOver50
                    + ", mRssiChain50To55: "
                    + mRssiChain50To55
                    + ", mRssiChain55To60: "
                    + mRssiChain55To60
                    + ", mRssiChain60To65: "
                    + mRssiChain60To65
                    + ", mRssiChain65To70: "
                    + mRssiChain65To70
                    + ", mRssiChain70To75: "
                    + mRssiChain70To75
                    + ", mRssiChain75To80: "
                    + mRssiChain75To80
                    + ", mRssiChain80To85: "
                    + mRssiChain80To85
                    + ", mRssiChain85To90: "
                    + mRssiChain85To90
                    + ", mRssiChainUnder90: "
                    + mRssiChainUnder90
                    + ",\n"
                    + "    mRssiDeltaUnder2: "
                    + mRssiDeltaUnder2
                    + ", mRssiDelta2To5: "
                    + mRssiDelta2To5
                    + ", mRssiDelta5To8: "
                    + mRssiDelta5To8
                    + ", mRssiDelta8To11: "
                    + mRssiDelta8To11
                    + ", mRssiDeltaOver11: "
                    + mRssiDeltaOver11
                    + "\n  ";

            if (true) {
                str = str + "    mAntennaSwitchCount: " + mAntennaSwitchCount + "\n"
                    + "    mRetxiPaBf: " + mRetxiPaBf + "\n"
                    + "    mRetxePaBf: " + mRetxePaBf + "\n"
                    + "    mRetxiPaDiv: " + mRetxiPaDiv + "\n"
                    + "    mRetxePaDiv: " + mRetxePaDiv + "\n"
                    + "    mChannelCountVeryBad: " + mChannelCountVeryBad + "\n"
                    + "    mChannelCountBad: " + mChannelCountBad + "\n"
                    + "    mChannelCountOk: " + mChannelCountOk + "\n"
                    + "    mChannelCountGood: " + mChannelCountGood + "\n"
                    + "    mTxBufferQueueCount: " + mTxBufferQueueCount + "\n";
            }

            return str + " }";
        }
    }

    /**
 * Controller Health Monitoring Event (0x0B and 0x0C).
 * Provides diagnostic information about HCI transport, power management,
 * and active connections.
 *
 * @hide
 */
@SystemApi
@SuppressLint("UnflaggedApi")
public static final class BqrControllerHealth implements Parcelable {
    private static final String TAG =
            BluetoothQualityReport.TAG + "." + BqrControllerHealth.class.getSimpleName();

    private final int mQualityReportId;
    private final long mPacketCountHostToController;
    private final long mPacketCountControllerToHost;
    private final int mLastPacketLengthHostToController;
    private final int mLastPacketLengthControllerToHost;
    private final long mTotalBtWakeCount;
    private final long mTotalHostWakeCount;
    private final long mLastBtWakeTimestamp;
    private final long mLastHostWakeTimestamp;
    private final long mResetTimestamp;
    private final long mCurrentTimestamp;
    private final long mIsWatchdogTimerAboutToExpire;
    private final int mCoexStatusMask;
    private final int mTotalLinksBrEdrLeActive;
    private final int mTotalLinksBrEdrSniff;
    private final int mTotalLinksCis;
    private final int mIsScoActive;

    private BqrControllerHealth(byte[] rawData, int offset) {
        if (rawData == null || rawData.length <= offset) {
            throw new IllegalArgumentException(
                    TAG + ": BQR Controller Health raw data length is abnormal.");
        }

        ByteBuffer buf = ByteBuffer.wrap(rawData, offset, rawData.length - offset)
                                   .asReadOnlyBuffer();
        buf.order(ByteOrder.LITTLE_ENDIAN);

        mQualityReportId = buf.get() & 0xFF;
        mPacketCountHostToController = buf.getInt() & 0xFFFFFFFFL;
        mPacketCountControllerToHost = buf.getInt() & 0xFFFFFFFFL;
        mLastPacketLengthHostToController = buf.getShort() & 0xFFFF;
        mLastPacketLengthControllerToHost = buf.getShort() & 0xFFFF;
        mTotalBtWakeCount = buf.getInt() & 0xFFFFFFFFL;
        mTotalHostWakeCount = buf.getInt() & 0xFFFFFFFFL;
        mLastBtWakeTimestamp = buf.getInt() & 0xFFFFFFFFL;
        mLastHostWakeTimestamp = buf.getInt() & 0xFFFFFFFFL;
        mResetTimestamp = buf.getInt() & 0xFFFFFFFFL;
        mCurrentTimestamp = buf.getInt() & 0xFFFFFFFFL;
        mIsWatchdogTimerAboutToExpire = buf.getInt() & 0xFFFFFFFFL;
        mCoexStatusMask = buf.getShort() & 0xFFFF;
        mTotalLinksBrEdrLeActive = buf.get() & 0xFF;
        mTotalLinksBrEdrSniff = buf.get() & 0xFF;
        mTotalLinksCis = buf.get() & 0xFF;
        mIsScoActive = buf.get() & 0xFF;
    }

    private BqrControllerHealth(Parcel in) {
        mQualityReportId = in.readInt();
        mPacketCountHostToController = in.readLong();
        mPacketCountControllerToHost = in.readLong();
        mLastPacketLengthHostToController = in.readInt();
        mLastPacketLengthControllerToHost = in.readInt();
        mTotalBtWakeCount = in.readLong();
        mTotalHostWakeCount = in.readLong();
        mLastBtWakeTimestamp = in.readLong();
        mLastHostWakeTimestamp = in.readLong();
        mResetTimestamp = in.readLong();
        mCurrentTimestamp = in.readLong();
        mIsWatchdogTimerAboutToExpire = in.readLong();
        mCoexStatusMask = in.readInt();
        mTotalLinksBrEdrLeActive = in.readInt();
        mTotalLinksBrEdrSniff = in.readInt();
        mTotalLinksCis = in.readInt();
        mIsScoActive = in.readInt();
    }

    /** @hide
     * Quality report ID (0x0B or 0x0C)
    */
    @SystemApi
    public int getQualityReportId() {
        return mQualityReportId;
    }

    /** @hide
     *   Total count of packets sent from Host to Controller over HCI transport.This field is employed for the purpose of debugging HCI (e.g., UART) issues.Behavior: the counters reset when the controller received HCI reset.
     */
    @SystemApi
    public long getPacketCountHostToController() {
        return mPacketCountHostToController;
    }

    /** @hide
     * Total count of HCI Event packets sent to Host.This field is employed for the purpose of debugging HCI (e.g., UART) issues.Behavior: the counters reset when the controller received HCI reset.
    */
    @SystemApi
    public long getPacketCountControllerToHost() {
        return mPacketCountControllerToHost;
    }

    /** @hide
     * Length of the last HCI packet sent to Host UART.Note: HCI Packet Length max 2 octet (Include HCI, ACL, SCO, ISO)
    */
    @SystemApi
    public int getLastPacketLengthHostToController() {
        return mLastPacketLengthHostToController;
    }

    /** @hide
     * Length of the last HCI packet recevied to Host UART.Note: HCI Packet Length max 2 octet (Include HCI, ACL, SCO, ISO)
    */
    @SystemApi
    public int getLastPacketLengthControllerToHost() {
        return mLastPacketLengthControllerToHost;
    }

    /** @hide
     * The aggregate tally of BT_Wake pin assertions by the Host entity.This field serves as a diagnostic tool for debugging power-related issues.Behavior: the counters reset when the controller received HCI reset.
    */
    @SystemApi
    public long getTotalBtWakeCount() {
        return mTotalBtWakeCount;
    }

    /** @hide
     * Aggregate calculation of Host_Wake pin assertions initiated by the Controller.This field serves as a diagnostic tool for debugging power-related issues.
    */
    @SystemApi
    public long getTotalHostWakeCount() {
        return mTotalHostWakeCount;
    }

    /** @hide
     * Last Timestamp when Host Asserted BT_Wake Pin.This field is implemented for the purpose of debugging Power issues
    */
    @SystemApi
    public long getLastBtWakeTimestamp() {
        return mLastBtWakeTimestamp;
    }

    /** @hide
     * The most recent timestamp when the controller asserted the Host_Wake pin.This field is used for debugging power issues.
    */
    @SystemApi
    public long getLastHostWakeTimestamp() {
        return mLastHostWakeTimestamp;
    }

    /** @hide
     * Timestamp indicating the completion of the most recent HCI Reset.This field is utilized for the express purpose of facilitating the resolution of timing-related issues.It should serve as the initial recording point against which all other items are referenced.
    */
    @SystemApi
    public long getResetTimestamp() {
        return mResetTimestamp;
    }

    /** @hide
     * The present time when this event is generated.This field is utilized for the purpose of troubleshooting timing discrepancies. It should serve as the trigger recording point that all other elements reference.
    */
    @SystemApi
    public long getCurrentTimestamp() {
        return mCurrentTimestamp;
    }

    /** @hide
     * Flag to denote that this health status event is generated by the controller as an early warning of watch dog expiration. The current timestamp serves to indicate the time of occurrence.
    */
    @SystemApi
    public boolean isWatchdogTimerAboutToExpire() {
        return mIsWatchdogTimerAboutToExpire != 0;
    }

    /** @hide
     * Coex status
    */
    @SystemApi
    public int getCoexStatusMask() {
        return mCoexStatusMask;
    }

    /** @hide
     * Total link count of BR/EDR/LE in Active state
    */
    @SystemApi
    public int getTotalLinksBrEdrLeActive() {
        return mTotalLinksBrEdrLeActive;
    }

    /** @hide
     * Total link count of BR/EDR in Sniff/Idle state.
    */
    @SystemApi
    public int getTotalLinksBrEdrSniff() {
        return mTotalLinksBrEdrSniff;
    }

    /** @hide
     * Total link count of ISO.
    */
    @SystemApi
    public int getTotalLinksCis() {
        return mTotalLinksCis;
    }

    /** @hide
     * Indicator to check if the SCO link is currently activated
    */
    @SystemApi
    public boolean isScoActive() {
        return mIsScoActive != 0;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(mQualityReportId);
        dest.writeLong(mPacketCountHostToController);
        dest.writeLong(mPacketCountControllerToHost);
        dest.writeInt(mLastPacketLengthHostToController);
        dest.writeInt(mLastPacketLengthControllerToHost);
        dest.writeLong(mTotalBtWakeCount);
        dest.writeLong(mTotalHostWakeCount);
        dest.writeLong(mLastBtWakeTimestamp);
        dest.writeLong(mLastHostWakeTimestamp);
        dest.writeLong(mResetTimestamp);
        dest.writeLong(mCurrentTimestamp);
        dest.writeLong(mIsWatchdogTimerAboutToExpire);
        dest.writeInt(mCoexStatusMask);
        dest.writeInt(mTotalLinksBrEdrLeActive);
        dest.writeInt(mTotalLinksBrEdrSniff);
        dest.writeInt(mTotalLinksCis);
        dest.writeInt(mIsScoActive);
    }

    /** @hide */
    @SystemApi
    public static final @NonNull Parcelable.Creator<BqrControllerHealth> CREATOR =
            new Parcelable.Creator<BqrControllerHealth>() {
                public BqrControllerHealth createFromParcel(Parcel in) {
                    return new BqrControllerHealth(in);
                }

                public BqrControllerHealth[] newArray(int size) {
                    return new BqrControllerHealth[size];
                }
            };

    @Override
    @NonNull
    public String toString() {
        return "  BqrControllerHealth: {\n"
                + "    mQualityReportId: " + mQualityReportId + "\n"
                + "    mPacketCountHostToController: " + mPacketCountHostToController + "\n"
                + "    mPacketCountControllerToHost: " + mPacketCountControllerToHost + "\n"
                + "    mLastPacketLengthHostToController: " + mLastPacketLengthHostToController + "\n"
                + "    mLastPacketLengthControllerToHost: " + mLastPacketLengthControllerToHost + "\n"
                + "    mTotalBtWakeCount: " + mTotalBtWakeCount + "\n"
                + "    mTotalHostWakeCount: " + mTotalHostWakeCount + "\n"
                + "    mLastBtWakeTimestamp: " + mLastBtWakeTimestamp + "\n"
                + "    mLastHostWakeTimestamp: " + mLastHostWakeTimestamp + "\n"
                + "    mResetTimestamp: " + mResetTimestamp + "\n"
                + "    mCurrentTimestamp: " + mCurrentTimestamp + "\n"
                + "    mIsWatchdogTimerAboutToExpire: " + mIsWatchdogTimerAboutToExpire + "\n"
                + "    mCoexStatusMask: 0x" + Integer.toHexString(mCoexStatusMask) + "\n"
                + "    mTotalLinksBrEdrLeActive: " + mTotalLinksBrEdrLeActive + "\n"
                + "    mTotalLinksBrEdrSniff: " + mTotalLinksBrEdrSniff + "\n"
                + "    mTotalLinksCis: " + mTotalLinksCis + "\n"
                + "    mIsScoActive: " + mIsScoActive + "\n"
                + "  }";
    }
}


    /**
     * Vendor-specific extension: Quality Monitor extra fields for QC BQR5.
     * Parsed when {@link #QUALITY_REPORT_ID_MONITOR} is received with vendorBqr5=true.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final class BqrVsQualityMonitor implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + ".BqrVsQualityMonitor";

        private final int mPowerLevelInDbm;
        private final long mCrcErrorCount;
        private final long mDecryptErrorCount;
        private final long mLastSniffStartTimestamp;
        private final long mLastActiveStartTimestamp;
        private final long mcrcErrorCountBasicRate;
        private final long mcrcErrorCountEdr2Mbps;
        private final long mcrcErrorCountEdr3Mbps;
        private final long mCrcErrorCountQhsP2;
        private final long mCrcErrorCountQhsP3;
        private final long mCrcErrorCountQhsP4;
        private final long mCrcErrorCountQhsP5;
        private final long mCrcErrorCountQhsP6;
        private final long mHecErrorCount;
        private final int mConnectionState;
        private final long mNativeClock;
        private final int mPreferredRate;
        //v7 vendor params
        private final int mRssiChain0;
        private final int mRssiChain1;
        private final int mTxPowerChain0;
        private final int mTxPowerChain1;
        private final int mReTxPowerChain0;
        private final int mReTxPowerChain1;
        private final int mBfStateForTx;
        private final int mBfStateForReTx;
        private final int mDivStateForTx;
        private final int mDivStateForReTx;
        private final long mTotalTxPkts;
        private final long mTotalTxPktsChain0;
        private final long mTotalTxPktsChain1;
        private final long mTotalTxPktsEpa;
        private final long mTotalTxPktsBeamforming;
        private final int mAgcGainChain0;
        private final int mAgcGainChain1;
        private final int mDigiAgcGainChain0;
        private final int mDigiAgcGainChain1;
        private final int mOverallLinkQuality;
        private final int mTxLinkQuality;
        private final int mRxLinkQuality;
        private final int mRxMrcStatus;

        private BqrVsQualityMonitor(byte[] rawData, int offset, int versionSupported) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }
            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);
            // Fields are read only when sufficient bytes remain — a QC BQR5 MONITOR event
            // may omit the extended fields if the controller does not support them.
            mPowerLevelInDbm = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
            mCrcErrorCount = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
            mDecryptErrorCount = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
            mLastSniffStartTimestamp = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
            mLastActiveStartTimestamp = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
            if (versionSupported >= BQR_VERSION_7_0) {
                mcrcErrorCountBasicRate = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mcrcErrorCountEdr2Mbps = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mcrcErrorCountEdr3Mbps = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mCrcErrorCountQhsP2 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mCrcErrorCountQhsP3 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mCrcErrorCountQhsP4 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mCrcErrorCountQhsP5 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mCrcErrorCountQhsP6 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mHecErrorCount = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mConnectionState = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mNativeClock = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mPreferredRate = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mRssiChain0 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mRssiChain1 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mTxPowerChain0 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mTxPowerChain1 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mReTxPowerChain0 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mReTxPowerChain1 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mBfStateForTx = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mBfStateForReTx = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mDivStateForTx = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mDivStateForReTx = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mTotalTxPkts = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mTotalTxPktsChain0 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mTotalTxPktsChain1 = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mTotalTxPktsEpa = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mTotalTxPktsBeamforming = bqrBuf.remaining() >= 4 ? bqrBuf.getInt() & 0xFFFFFFFFL : 0;
                mAgcGainChain0 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mAgcGainChain1 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mDigiAgcGainChain0 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mDigiAgcGainChain1 = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mOverallLinkQuality = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mTxLinkQuality = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mRxLinkQuality = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
                mRxMrcStatus = bqrBuf.remaining() >= 1 ? bqrBuf.get() & 0xFF : 0;
            } else {
                mcrcErrorCountBasicRate = 0; mcrcErrorCountEdr2Mbps = 0; mcrcErrorCountEdr3Mbps = 0;
                mCrcErrorCountQhsP2 = 0; mCrcErrorCountQhsP3 = 0; mCrcErrorCountQhsP4 = 0;
                mCrcErrorCountQhsP5 = 0; mCrcErrorCountQhsP6 = 0; mHecErrorCount = 0;
                mConnectionState = 0; mNativeClock = 0; mPreferredRate = 0;
                mRssiChain0 = 0; mRssiChain1 = 0; mTxPowerChain0 = 0; mTxPowerChain1 = 0;
                mReTxPowerChain0 = 0; mReTxPowerChain1 = 0; mBfStateForTx = 0;
                mBfStateForReTx = 0; mDivStateForTx = 0; mDivStateForReTx = 0;
                mTotalTxPkts = 0; mTotalTxPktsChain0 = 0; mTotalTxPktsChain1 = 0;
                mTotalTxPktsEpa = 0; mTotalTxPktsBeamforming = 0;
                mAgcGainChain0 = 0; mAgcGainChain1 = 0; mDigiAgcGainChain0 = 0;
                mDigiAgcGainChain1 = 0; mOverallLinkQuality = 0; mTxLinkQuality = 0;
                mRxLinkQuality = 0; mRxMrcStatus = 0;
            }
        }

        private BqrVsQualityMonitor(Parcel in) {
            mPowerLevelInDbm = in.readInt();
            mCrcErrorCount = in.readLong();
            mDecryptErrorCount = in.readLong();
            mLastSniffStartTimestamp = in.readLong();
            mLastActiveStartTimestamp = in.readLong();
            mcrcErrorCountBasicRate = in.readLong();
            mcrcErrorCountEdr2Mbps = in.readLong();
            mcrcErrorCountEdr3Mbps = in.readLong();
            mCrcErrorCountQhsP2 = in.readLong();
            mCrcErrorCountQhsP3 = in.readLong();
            mCrcErrorCountQhsP4 = in.readLong();
            mCrcErrorCountQhsP5 = in.readLong();
            mCrcErrorCountQhsP6 = in.readLong();
            mHecErrorCount = in.readLong();
            mConnectionState = in.readInt();
            mNativeClock = in.readLong();
            mPreferredRate = in.readInt();
            mRssiChain0 = in.readInt();
            mRssiChain1 = in.readInt();
            mTxPowerChain0 = in.readInt();
            mTxPowerChain1 = in.readInt();
            mReTxPowerChain0 = in.readInt();
            mReTxPowerChain1 = in.readInt();
            mBfStateForTx = in.readInt();
            mBfStateForReTx = in.readInt();
            mDivStateForTx = in.readInt();
            mDivStateForReTx = in.readInt();
            mTotalTxPkts = in.readLong();
            mTotalTxPktsChain0 = in.readLong();
            mTotalTxPktsChain1 = in.readLong();
            mTotalTxPktsEpa = in.readLong();
            mTotalTxPktsBeamforming = in.readLong();
            mAgcGainChain0 = in.readInt();
            mAgcGainChain1 = in.readInt();
            mDigiAgcGainChain0 = in.readInt();
            mDigiAgcGainChain1 = in.readInt();
            mOverallLinkQuality = in.readInt();
            mTxLinkQuality = in.readInt();
            mRxLinkQuality = in.readInt();
            mRxMrcStatus = in.readInt();
        }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getPowerLevelInDbm() { return mPowerLevelInDbm; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCount() { return mCrcErrorCount; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getDecryptErrorCount() { return mDecryptErrorCount; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastSniffStartTimestamp() { return mLastSniffStartTimestamp; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getLastActiveStartTimestamp() { return mLastActiveStartTimestamp; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountBasicRate() { return mcrcErrorCountBasicRate; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountEdr2Mbps() { return mcrcErrorCountEdr2Mbps; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountEdr3Mbps() { return mcrcErrorCountEdr3Mbps; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountQhsP2() { return mCrcErrorCountQhsP2; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountQhsP3() { return mCrcErrorCountQhsP3; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountQhsP4() { return mCrcErrorCountQhsP4; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountQhsP5() { return mCrcErrorCountQhsP5; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getCrcErrorCountQhsP6() { return mCrcErrorCountQhsP6; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getHecErrorCount() { return mHecErrorCount; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getConnectionState() { return mConnectionState; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getNativeClock() { return mNativeClock; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getPreferredRate() { return mPreferredRate; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getRssiChain0() { return mRssiChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getRssiChain1() { return mRssiChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getTxPowerChain0() { return mTxPowerChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getTxPowerChain1() { return mTxPowerChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getReTxPowerChain0() { return mReTxPowerChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getReTxPowerChain1() { return mReTxPowerChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getBfStateForTx() { return mBfStateForTx; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getBfStateForReTx() { return mBfStateForReTx; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getDivStateForTx() { return mDivStateForTx; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getDivStateForReTx() { return mDivStateForReTx; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getTotalTxPkts() { return mTotalTxPkts; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getTotalTxPktsChain0() { return mTotalTxPktsChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getTotalTxPktsChain1() { return mTotalTxPktsChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getTotalTxPktsEpa() { return mTotalTxPktsEpa; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public long getTotalTxPktsBeamforming() { return mTotalTxPktsBeamforming; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getAgcGainChain0() { return mAgcGainChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getAgcGainChain1() { return mAgcGainChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getDigiAgcGainChain0() { return mDigiAgcGainChain0; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getDigiAgcGainChain1() { return mDigiAgcGainChain1; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getOverallLinkQuality() { return mOverallLinkQuality; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getTxLinkQuality() { return mTxLinkQuality; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getRxLinkQuality() { return mRxLinkQuality; }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public int getRxMrcStatus() { return mRxMrcStatus; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public int describeContents() { return 0; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeInt(mPowerLevelInDbm);
            dest.writeLong(mCrcErrorCount);
            dest.writeLong(mDecryptErrorCount);
            dest.writeLong(mLastSniffStartTimestamp);
            dest.writeLong(mLastActiveStartTimestamp);
            dest.writeLong(mcrcErrorCountBasicRate);
            dest.writeLong(mcrcErrorCountEdr2Mbps);
            dest.writeLong(mcrcErrorCountEdr3Mbps);
            dest.writeLong(mCrcErrorCountQhsP2);
            dest.writeLong(mCrcErrorCountQhsP3);
            dest.writeLong(mCrcErrorCountQhsP4);
            dest.writeLong(mCrcErrorCountQhsP5);
            dest.writeLong(mCrcErrorCountQhsP6);
            dest.writeLong(mHecErrorCount);
            dest.writeInt(mConnectionState);
            dest.writeLong(mNativeClock);
            dest.writeInt(mPreferredRate);
            dest.writeInt(mRssiChain0);
            dest.writeInt(mRssiChain1);
            dest.writeInt(mTxPowerChain0);
            dest.writeInt(mTxPowerChain1);
            dest.writeInt(mReTxPowerChain0);
            dest.writeInt(mReTxPowerChain1);
            dest.writeInt(mBfStateForTx);
            dest.writeInt(mBfStateForReTx);
            dest.writeInt(mDivStateForTx);
            dest.writeInt(mDivStateForReTx);
            dest.writeLong(mTotalTxPkts);
            dest.writeLong(mTotalTxPktsChain0);
            dest.writeLong(mTotalTxPktsChain1);
            dest.writeLong(mTotalTxPktsEpa);
            dest.writeLong(mTotalTxPktsBeamforming);
            dest.writeInt(mAgcGainChain0);
            dest.writeInt(mAgcGainChain1);
            dest.writeInt(mDigiAgcGainChain0);
            dest.writeInt(mDigiAgcGainChain1);
            dest.writeInt(mOverallLinkQuality);
            dest.writeInt(mTxLinkQuality);
            dest.writeInt(mRxLinkQuality);
            dest.writeInt(mRxMrcStatus);
        }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final @NonNull Parcelable.Creator<BqrVsQualityMonitor> CREATOR =
                new Parcelable.Creator<BqrVsQualityMonitor>() {
                    public BqrVsQualityMonitor createFromParcel(Parcel in) {
                        return new BqrVsQualityMonitor(in);
                    }
                    public BqrVsQualityMonitor[] newArray(int size) {
                        return new BqrVsQualityMonitor[size];
                    }
                };

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("  BqrVsQualityMonitor: {\n")
                    .append("    mPowerLevelInDbm: ").append(mPowerLevelInDbm)
                    .append(", mCrcErrorCount: ").append(mCrcErrorCount)
                    .append(", mDecryptErrorCount: ").append(mDecryptErrorCount)
                    .append(", mLastSniffStartTimestamp: ").append(mLastSniffStartTimestamp)
                    .append(", mLastActiveStartTimestamp: ").append(mLastActiveStartTimestamp)
                    .append(",\n  mcrcErrorCountBasicRate: ").append(mcrcErrorCountBasicRate)
                    .append(", mcrcErrorCountEdr2Mbps: ").append(mcrcErrorCountEdr2Mbps)
                    .append(", mcrcErrorCountEdr3Mbps: ").append(mcrcErrorCountEdr3Mbps)
                    .append(", mCrcErrorCountQhsP2: ").append(mCrcErrorCountQhsP2)
                    .append(", mCrcErrorCountQhsP3: ").append(mCrcErrorCountQhsP3)
                    .append(",\n  mCrcErrorCountQhsP4: ").append(mCrcErrorCountQhsP4)
                    .append(", mCrcErrorCountQhsP5: ").append(mCrcErrorCountQhsP5)
                    .append(", mCrcErrorCountQhsP6: ").append(mCrcErrorCountQhsP6)
                    .append(", mHecErrorCount: ").append(mHecErrorCount)
                    .append(", mConnectionState: ").append(mConnectionState)
                    .append(", mNativeClock: ").append(mNativeClock)
                    .append(", mPreferredRate: ").append(mPreferredRate)
                    .append(",\n  mRssiChain0: ").append(mRssiChain0)
                    .append(", mRssiChain1: ").append(mRssiChain1)
                    .append(", mTxPowerChain0: ").append(mTxPowerChain0)
                    .append(", mTxPowerChain1: ").append(mTxPowerChain1)
                    .append(", mReTxPowerChain0: ").append(mReTxPowerChain0)
                    .append(", mReTxPowerChain1: ").append(mReTxPowerChain1)
                    .append(", mBfStateForTx: ").append(mBfStateForTx)
                    .append(", mBfStateForReTx: ").append(mBfStateForReTx)
                    .append(",\n  mDivStateForTx: ").append(mDivStateForTx)
                    .append(", mDivStateForReTx: ").append(mDivStateForReTx)
                    .append(", mTotalTxPkts: ").append(mTotalTxPkts)
                    .append(", mTotalTxPktsChain0: ").append(mTotalTxPktsChain0)
                    .append(", mTotalTxPktsChain1: ").append(mTotalTxPktsChain1)
                    .append(", mTotalTxPktsEpa: ").append(mTotalTxPktsEpa)
                    .append(", mTotalTxPktsBeamforming: ").append(mTotalTxPktsBeamforming)
                    .append(",\n  mAgcGainChain0: ").append(mAgcGainChain0)
                    .append(", mAgcGainChain1: ").append(mAgcGainChain1)
                    .append(", mDigiAgcGainChain0: ").append(mDigiAgcGainChain0)
                    .append(", mDigiAgcGainChain1: ").append(mDigiAgcGainChain1)
                    .append(", mOverallLinkQuality: ").append(mOverallLinkQuality)
                    .append(", mTxLinkQuality: ").append(mTxLinkQuality)
                    .append(", mRxLinkQuality: ").append(mRxLinkQuality)
                    .append(", mRxMrcStatus: ").append(mRxMrcStatus);
            sb.append("\n  }");
            return sb.toString();
        }
    }

    /**
     * Vendor-specific Discovery Monitoring report. Received as a sub-type of
     * {@link #QUALITY_REPORT_ID_VENDOR_SPECIFIC} with sub-id {@link #QUALITY_REPORT_ID_VS_DISC_MONITOR}.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final class BqrVsDiscoveryMonitoring implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + ".BqrVsDiscoveryMonitoring";

        private final long mInquiryCount;
        private final long mInquiryScanWindowCount;
        private final long mInquiryScanWindowDuration;
        private final long mPageScanWindowCount;
        private final long mPageScanWindowDuration;
        private final long mBleAdvertisementCount;
        private final long mBleScanWindowCount;
        private final long mBleScanWindowDuration;
        private final long mBleScanRequestCount;
        private final long mBleScanResponseCount;

        private BqrVsDiscoveryMonitoring(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }
            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);
            mInquiryCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mInquiryScanWindowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mInquiryScanWindowDuration = bqrBuf.getInt() & 0xFFFFFFFFL;
            mPageScanWindowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mPageScanWindowDuration = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBleAdvertisementCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBleScanWindowCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBleScanWindowDuration = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBleScanRequestCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mBleScanResponseCount = bqrBuf.getInt() & 0xFFFFFFFFL;
        }

        private BqrVsDiscoveryMonitoring(Parcel in) {
            mInquiryCount = in.readLong();
            mInquiryScanWindowCount = in.readLong();
            mInquiryScanWindowDuration = in.readLong();
            mPageScanWindowCount = in.readLong();
            mPageScanWindowDuration = in.readLong();
            mBleAdvertisementCount = in.readLong();
            mBleScanWindowCount = in.readLong();
            mBleScanWindowDuration = in.readLong();
            mBleScanRequestCount = in.readLong();
            mBleScanResponseCount = in.readLong();
        }

        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getInquiryCount() { return mInquiryCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getInquiryScanWindowCount() { return mInquiryScanWindowCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getInquiryScanWindowDuration() { return mInquiryScanWindowDuration; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getPageScanWindowCount() { return mPageScanWindowCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getPageScanWindowDuration() { return mPageScanWindowDuration; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getBleAdvertisementCount() { return mBleAdvertisementCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getBleScanWindowCount() { return mBleScanWindowCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getBleScanWindowDuration() { return mBleScanWindowDuration; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getBleScanRequestCount() { return mBleScanRequestCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getBleScanResponseCount() { return mBleScanResponseCount; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public int describeContents() { return 0; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeLong(mInquiryCount);
            dest.writeLong(mInquiryScanWindowCount);
            dest.writeLong(mInquiryScanWindowDuration);
            dest.writeLong(mPageScanWindowCount);
            dest.writeLong(mPageScanWindowDuration);
            dest.writeLong(mBleAdvertisementCount);
            dest.writeLong(mBleScanWindowCount);
            dest.writeLong(mBleScanWindowDuration);
            dest.writeLong(mBleScanRequestCount);
            dest.writeLong(mBleScanResponseCount);
        }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final @NonNull Parcelable.Creator<BqrVsDiscoveryMonitoring> CREATOR =
                new Parcelable.Creator<BqrVsDiscoveryMonitoring>() {
                    public BqrVsDiscoveryMonitoring createFromParcel(Parcel in) {
                        return new BqrVsDiscoveryMonitoring(in);
                    }
                    public BqrVsDiscoveryMonitoring[] newArray(int size) {
                        return new BqrVsDiscoveryMonitoring[size];
                    }
                };

        @Override
        public String toString() {
            return "  BqrVsDiscoveryMonitoring: {\n"
                    + "    mInquiryCount: " + mInquiryCount
                    + ", mInquiryScanWindowCount: " + mInquiryScanWindowCount
                    + ", mInquiryScanWindowDuration: " + mInquiryScanWindowDuration
                    + ", mPageScanWindowCount: " + mPageScanWindowCount
                    + ", mPageScanWindowDuration: " + mPageScanWindowDuration
                    + ", mBleAdvertisementCount: " + mBleAdvertisementCount
                    + ", mBleScanWindowCount: " + mBleScanWindowCount
                    + ", mBleScanWindowDuration: " + mBleScanWindowDuration
                    + ", mBleScanRequestCount: " + mBleScanRequestCount
                    + ", mBleScanResponseCount: " + mBleScanResponseCount
                    + "\n  }";
        }
    }

    /**
     * Vendor-specific Misc Monitoring report. Received as a sub-type of
     * {@link #QUALITY_REPORT_ID_VENDOR_SPECIFIC} with sub-id {@link #QUALITY_REPORT_ID_VS_MISC_MONITOR}.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final class BqrVsMiscMonitoring implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + ".BqrVsMiscMonitoring";

        private final long mRadioWakeupCount;
        private final long mHciWakeupCount;
        private final long mErrorWakeupCount;
        private final long mCoexRejectCount;

        private BqrVsMiscMonitoring(byte[] rawData, int offset) {
            if (rawData == null || rawData.length <= offset) {
                throw new IllegalArgumentException(TAG + ": BQR raw data length is abnormal.");
            }
            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);
            mRadioWakeupCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mHciWakeupCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mErrorWakeupCount = bqrBuf.getInt() & 0xFFFFFFFFL;
            mCoexRejectCount = bqrBuf.getInt() & 0xFFFFFFFFL;
        }

        private BqrVsMiscMonitoring(Parcel in) {
            mRadioWakeupCount = in.readLong();
            mHciWakeupCount = in.readLong();
            mErrorWakeupCount = in.readLong();
            mCoexRejectCount = in.readLong();
        }

        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getRadioWakeupCount() { return mRadioWakeupCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getHciWakeupCount() { return mHciWakeupCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getErrorWakeupCount() { return mErrorWakeupCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public long getCoexRejectCount() { return mCoexRejectCount; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public int describeContents() { return 0; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeLong(mRadioWakeupCount);
            dest.writeLong(mHciWakeupCount);
            dest.writeLong(mErrorWakeupCount);
            dest.writeLong(mCoexRejectCount);
        }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final @NonNull Parcelable.Creator<BqrVsMiscMonitoring> CREATOR =
                new Parcelable.Creator<BqrVsMiscMonitoring>() {
                    public BqrVsMiscMonitoring createFromParcel(Parcel in) {
                        return new BqrVsMiscMonitoring(in);
                    }
                    public BqrVsMiscMonitoring[] newArray(int size) {
                        return new BqrVsMiscMonitoring[size];
                    }
                };

        @Override
        public String toString() {
            return "  BqrVsMiscMonitoring: {\n"
                    + "    mRadioWakeupCount: " + mRadioWakeupCount
                    + ", mHciWakeupCount: " + mHciWakeupCount
                    + ", mErrorWakeupCount: " + mErrorWakeupCount
                    + ", mCoexRejectCount: " + mCoexRejectCount
                    + "\n  }";
        }
    }

    /**
     * Vendor-specific DBIG Monitoring report. Received as a sub-type of
     * {@link #QUALITY_REPORT_ID_VENDOR_SPECIFIC} with sub-id
     * {@link #QUALITY_REPORT_ID_VS_DBIG_MONITOR}.
     *
     * @hide
     */
    @SystemApi
    @SuppressLint("UnflaggedApi")
    public static final class BqrVsDbigMonitoring implements Parcelable {
        private static final String TAG =
                BluetoothQualityReport.TAG + ".BqrVsDbigMonitoring";

        private final int mRole;
        private final int mStreamNum;
        private final int mCurrEventCount;

        private final int mTxStreamNum;
        private int mTxConnHandle;
        private int mTxPowerLevel;

        private final int mRxStreamNum;
        private final ArrayList<RxStreamInfo> mRxStreams;

        private int mPgoDirection;
        @Nullable private PgoOtaControl mPgoOtaControl;
        private int mPgoTxPowerLevel;

        private int mSgoDirection;
        @Nullable private SgoOtaControl mSgoOtaControl;
        private int mSgoRssi;
        private int mSgoLastRxCtrlEventCount;

        /** Per-BIS RX stream info. @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final class RxStreamInfo implements Parcelable {
            private final int mRxConnHandle;
            private final int mRssi;
            private final int mMicFailureCount;
            private final int mUnreceivedRxCount;

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public RxStreamInfo(int connHandle, int rssi, int micFailure, int unreceivedRx) {
                mRxConnHandle = connHandle;
                mRssi = rssi;
                mMicFailureCount = micFailure;
                mUnreceivedRxCount = unreceivedRx;
            }

            private RxStreamInfo(Parcel in) {
                mRxConnHandle = in.readInt();
                mRssi = in.readInt();
                mMicFailureCount = in.readInt();
                mUnreceivedRxCount = in.readInt();
            }

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getRxConnHandle() { return mRxConnHandle; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getRssi() { return mRssi; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getMicFailureCount() { return mMicFailureCount; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getUnreceivedRxCount() { return mUnreceivedRxCount; }

            @Override
            @SuppressLint("UnflaggedApi")
            public void writeToParcel(@NonNull Parcel dest, int flags) {
                dest.writeInt(mRxConnHandle);
                dest.writeInt(mRssi);
                dest.writeInt(mMicFailureCount);
                dest.writeInt(mUnreceivedRxCount);
            }

            @Override
            @SuppressLint("UnflaggedApi")
            public int describeContents() { return 0; }

            /** @hide */
            @SystemApi
            @SuppressLint("UnflaggedApi")
            public static final @NonNull Parcelable.Creator<RxStreamInfo> CREATOR =
                    new Parcelable.Creator<RxStreamInfo>() {
                        public RxStreamInfo createFromParcel(Parcel in) {
                            return new RxStreamInfo(in);
                        }
                        public RxStreamInfo[] newArray(int size) {
                            return new RxStreamInfo[size];
                        }
                    };

            @Override
            public String toString() {
                return "      RxStreamInfo: {"
                        + " mRxConnHandle: " + String.format("0x%04X", mRxConnHandle)
                        + ", mRssi: " + mRssi
                        + ", mMicFailureCount: " + mMicFailureCount
                        + ", mUnreceivedRxCount: " + mUnreceivedRxCount
                        + " }";
            }
        }

        /** PGO OTA control block. @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final class PgoOtaControl implements Parcelable {
            private final int mDbigId;
            private final int mSgoId;
            private final int[] mStatusBis;

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public PgoOtaControl(@NonNull ByteBuffer buf, int streamNum) {
                mStatusBis = new int[streamNum];
                mDbigId = buf.getShort() & 0xFFFF;
                mSgoId  = buf.getShort() & 0xFFFF;
                for (int i = 0; i < streamNum; i++) {
                    mStatusBis[i] = buf.getShort() & 0xFFFF;
                }
            }

            private PgoOtaControl(Parcel in) {
                mDbigId   = in.readInt();
                mSgoId    = in.readInt();
                mStatusBis = in.createIntArray();
            }

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getDbigId() { return mDbigId; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isDbigIndActive() { return (mDbigId & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isDbigNormalMode() { return ((mDbigId >> 1) & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getSgoId() { return mSgoId; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isSgoDefined() { return (mSgoId & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public @NonNull int[] getStatusBis() {
                return Arrays.copyOf(mStatusBis, mStatusBis.length);
            }

            @Override
            @SuppressLint("UnflaggedApi")
            public void writeToParcel(@NonNull Parcel dest, int flags) {
                dest.writeInt(mDbigId);
                dest.writeInt(mSgoId);
                dest.writeIntArray(mStatusBis);
            }

            @Override
            @SuppressLint("UnflaggedApi")
            public int describeContents() { return 0; }

            /** @hide */
            @SystemApi
            @SuppressLint("UnflaggedApi")
            public static final @NonNull Parcelable.Creator<PgoOtaControl> CREATOR =
                    new Parcelable.Creator<PgoOtaControl>() {
                        public PgoOtaControl createFromParcel(Parcel in) {
                            return new PgoOtaControl(in);
                        }
                        public PgoOtaControl[] newArray(int size) {
                            return new PgoOtaControl[size];
                        }
                    };

            @Override
            public String toString() {
                return "PgoOtaControl{ mDbigId=" + String.format("0x%04X", mDbigId)
                        + " (Active=" + isDbigIndActive()
                        + " NormalMode=" + isDbigNormalMode() + ")"
                        + ", mSgoId=" + String.format("0x%04X", mSgoId)
                        + " (SgoDefined=" + isSgoDefined() + ")"
                        + ", mStatusBis=" + Arrays.toString(mStatusBis) + "}";
            }
        }

        /** SGO OTA control block. @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final class SgoOtaControl implements Parcelable {
            private final int mDbigId;
            private final int mSgoId;
            private final int[] mStatusBis;

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public SgoOtaControl(@NonNull ByteBuffer buf, int streamNum) {
                mStatusBis = new int[streamNum];
                mDbigId = buf.getShort() & 0xFFFF;
                mSgoId  = buf.getShort() & 0xFFFF;
                for (int i = 0; i < streamNum; i++) {
                    mStatusBis[i] = buf.getShort() & 0xFFFF;
                }
            }

            private SgoOtaControl(Parcel in) {
                mDbigId    = in.readInt();
                mSgoId     = in.readInt();
                mStatusBis = in.createIntArray();
            }

            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getDbigId() { return mDbigId; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isDbigIndActive() { return (mDbigId & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isDbigNormalMode() { return ((mDbigId >> 1) & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public int getSgoId() { return mSgoId; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public boolean isSgoDefined() { return (mSgoId & 0x01) == 0x01; }
            /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
            public @NonNull int[] getStatusBis() {
                return Arrays.copyOf(mStatusBis, mStatusBis.length);
            }

            @Override
            @SuppressLint("UnflaggedApi")
            public void writeToParcel(@NonNull Parcel dest, int flags) {
                dest.writeInt(mDbigId);
                dest.writeInt(mSgoId);
                dest.writeIntArray(mStatusBis);
            }

            @Override
            @SuppressLint("UnflaggedApi")
            public int describeContents() { return 0; }

            /** @hide */
            @SystemApi
            @SuppressLint("UnflaggedApi")
            public static final @NonNull Parcelable.Creator<SgoOtaControl> CREATOR =
                    new Parcelable.Creator<SgoOtaControl>() {
                        public SgoOtaControl createFromParcel(Parcel in) {
                            return new SgoOtaControl(in);
                        }
                        public SgoOtaControl[] newArray(int size) {
                            return new SgoOtaControl[size];
                        }
                    };

            @Override
            public String toString() {
                return "SgoOtaControl{ mDbigId=" + String.format("0x%04X", mDbigId)
                        + " (Active=" + isDbigIndActive()
                        + " NormalMode=" + isDbigNormalMode() + ")"
                        + ", mSgoId=" + String.format("0x%04X", mSgoId)
                        + " (SgoDefined=" + isSgoDefined() + ")"
                        + ", mStatusBis=" + Arrays.toString(mStatusBis) + "}";
            }
        }

        private BqrVsDbigMonitoring(byte[] rawData, int offset) {
            ByteBuffer bqrBuf =
                    ByteBuffer.wrap(rawData, offset, rawData.length - offset).asReadOnlyBuffer();
            bqrBuf.order(ByteOrder.LITTLE_ENDIAN);

            mRole            = bqrBuf.get() & 0xFF;
            mStreamNum       = bqrBuf.get() & 0xFF;
            mCurrEventCount  = bqrBuf.getShort() & 0xFFFF;

            mTxStreamNum = bqrBuf.get() & 0xFF;
            if (mTxStreamNum > 0) {
                mTxConnHandle  = bqrBuf.getShort() & 0xFFFF;
                mTxPowerLevel  = bqrBuf.get() & 0xFF;
            }

            mRxStreamNum = bqrBuf.get() & 0xFF;
            mRxStreams = new ArrayList<>(mRxStreamNum);
            for (int i = 0; i < mRxStreamNum; i++) {
                int rxConnHandle = bqrBuf.getShort() & 0xFFFF;
                int rssi         = bqrBuf.get();
                int micFailure   = bqrBuf.get();
                int unreceivedRx = bqrBuf.getShort() & 0xFFFF;
                mRxStreams.add(new RxStreamInfo(rxConnHandle, rssi, micFailure, unreceivedRx));
            }

            // PGO block — optional, guarded by remaining bytes
            final int PGO_MIN_BLOCK_SIZE = 9;
            if (bqrBuf.remaining() >= 1) {
                mPgoDirection = bqrBuf.get() & 0xFF;
                if (mPgoDirection != 0) {
                    if (bqrBuf.remaining() >= PGO_MIN_BLOCK_SIZE) {
                        mPgoOtaControl = new PgoOtaControl(bqrBuf, mStreamNum);
                        if (mPgoDirection == 1) {
                            mPgoTxPowerLevel = bqrBuf.get() & 0xFF;
                        } else {
                            mSgoRssi = bqrBuf.get();
                            mSgoLastRxCtrlEventCount = bqrBuf.getShort() & 0xFFFF;
                        }
                    } else {
                        Log.w(TAG, "PGO direction non-zero but insufficient bytes: "
                                + bqrBuf.remaining());
                    }
                }
            }

            // SGO block — optional, guarded by remaining bytes
            final int SGO_MIN_BLOCK_SIZE = 11;
            if (bqrBuf.remaining() >= 1) {
                mSgoDirection = bqrBuf.get() & 0xFF;
                if (mSgoDirection != 0) {
                    if (bqrBuf.remaining() >= SGO_MIN_BLOCK_SIZE) {
                        mSgoOtaControl = new SgoOtaControl(bqrBuf, mStreamNum);
                        if (mSgoDirection == 1) {
                            mPgoTxPowerLevel = bqrBuf.get() & 0xFF;
                        } else {
                            mSgoRssi = bqrBuf.get();
                            mSgoLastRxCtrlEventCount = bqrBuf.getShort() & 0xFFFF;
                        }
                    } else {
                        Log.w(TAG, "SGO direction non-zero but insufficient bytes: "
                                + bqrBuf.remaining());
                    }
                }
            }
        }

        private BqrVsDbigMonitoring(Parcel in) {
            mRole           = in.readInt();
            mStreamNum      = in.readInt();
            mCurrEventCount = in.readInt();

            mTxStreamNum = in.readInt();
            if (mTxStreamNum > 0) {
                mTxConnHandle = in.readInt();
                mTxPowerLevel = in.readInt();
            }

            mRxStreamNum = in.readInt();
            mRxStreams = new ArrayList<>(mRxStreamNum);
            if (mRxStreamNum > 0) {
                in.readTypedList(mRxStreams, RxStreamInfo.CREATOR);
            }

            mPgoDirection = in.readInt();
            if (mPgoDirection != 0) {
                mPgoOtaControl = in.readTypedObject(PgoOtaControl.CREATOR);
                if (mPgoDirection == 1) {
                    mPgoTxPowerLevel = in.readInt();
                } else {
                    mSgoRssi = in.readInt();
                    mSgoLastRxCtrlEventCount = in.readInt();
                }
            }

            mSgoDirection = in.readInt();
            if (mSgoDirection != 0) {
                mSgoOtaControl = in.readTypedObject(SgoOtaControl.CREATOR);
                if (mSgoDirection == 1) {
                    mPgoTxPowerLevel = in.readInt();
                } else {
                    mSgoRssi = in.readInt();
                    mSgoLastRxCtrlEventCount = in.readInt();
                }
            }
        }

        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getRole() { return mRole; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getStreamNum() { return mStreamNum; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getCurrEventCount() { return mCurrEventCount; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getTxStreamNum() { return mTxStreamNum; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getTxConnHandle() { return mTxConnHandle; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getTxPowerLevel() { return mTxPowerLevel; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getRxStreamNum() { return mRxStreamNum; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public @NonNull List<RxStreamInfo> getRxStreams() {
            return new ArrayList<>(mRxStreams);
        }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getPgoDirection() { return mPgoDirection; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public @Nullable PgoOtaControl getPgoOtaControl() { return mPgoOtaControl; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getPgoTxPowerLevel() { return mPgoTxPowerLevel; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getSgoDirection() { return mSgoDirection; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public @Nullable SgoOtaControl getSgoOtaControl() { return mSgoOtaControl; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getSgoRssi() { return mSgoRssi; }
        /** @hide */ @SystemApi @SuppressLint("UnflaggedApi")
        public int getSgoLastRxCtrlEventCount() { return mSgoLastRxCtrlEventCount; }

        @Override
        @SuppressLint("UnflaggedApi")
        public int describeContents() { return 0; }

        /** @hide */
        @SystemApi
        @Override
        @SuppressLint("UnflaggedApi")
        public void writeToParcel(@NonNull Parcel dest, int flags) {
            dest.writeInt(mRole);
            dest.writeInt(mStreamNum);
            dest.writeInt(mCurrEventCount);

            dest.writeInt(mTxStreamNum);
            if (mTxStreamNum > 0) {
                dest.writeInt(mTxConnHandle);
                dest.writeInt(mTxPowerLevel);
            }

            dest.writeInt(mRxStreamNum);
            if (mRxStreamNum > 0) {
                dest.writeTypedList(mRxStreams);
            }

            dest.writeInt(mPgoDirection);
            if (mPgoDirection != 0 && mPgoOtaControl != null) {
                dest.writeTypedObject(mPgoOtaControl, flags);
                if (mPgoDirection == 1) {
                    dest.writeInt(mPgoTxPowerLevel);
                } else {
                    dest.writeInt(mSgoRssi);
                    dest.writeInt(mSgoLastRxCtrlEventCount);
                }
            }

            dest.writeInt(mSgoDirection);
            if (mSgoDirection != 0 && mSgoOtaControl != null) {
                dest.writeTypedObject(mSgoOtaControl, flags);
                if (mSgoDirection == 1) {
                    dest.writeInt(mPgoTxPowerLevel);
                } else {
                    dest.writeInt(mSgoRssi);
                    dest.writeInt(mSgoLastRxCtrlEventCount);
                }
            }
        }

        /** @hide */
        @SystemApi
        @SuppressLint("UnflaggedApi")
        public static final @NonNull Parcelable.Creator<BqrVsDbigMonitoring> CREATOR =
                new Parcelable.Creator<BqrVsDbigMonitoring>() {
                    public BqrVsDbigMonitoring createFromParcel(Parcel in) {
                        return new BqrVsDbigMonitoring(in);
                    }
                    public BqrVsDbigMonitoring[] newArray(int size) {
                        return new BqrVsDbigMonitoring[size];
                    }
                };

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("  BqrVsDbigMonitoring: {\n");
            sb.append("    mRole: ").append(mRole)
              .append(", mStreamNum: ").append(mStreamNum)
              .append(", mCurrEventCount: ").append(String.format("0x%04X", mCurrEventCount))
              .append("\n");
            sb.append("    TX: streamNum=").append(mTxStreamNum);
            if (mTxStreamNum > 0) {
                sb.append(" connHandle=").append(String.format("0x%04X", mTxConnHandle))
                  .append(" powerLevel=").append(String.format("0x%02X", mTxPowerLevel));
            }
            sb.append("\n    RX: streamNum=").append(mRxStreamNum).append("\n");
            for (RxStreamInfo info : mRxStreams) {
                sb.append("    ").append(info).append("\n");
            }
            sb.append("    PGO: direction=").append(mPgoDirection);
            if (mPgoDirection != 0 && mPgoOtaControl != null) {
                sb.append(" ").append(mPgoOtaControl);
                if (mPgoDirection == 1) {
                    sb.append(" txPowerLevel=").append(String.format("0x%02X", mPgoTxPowerLevel));
                } else {
                    sb.append(" sgoRssi=").append(mSgoRssi)
                      .append(" lastRxCtrlEventCount=")
                      .append(String.format("0x%04X", mSgoLastRxCtrlEventCount));
                }
            }
            sb.append("\n    SGO: direction=").append(mSgoDirection);
            if (mSgoDirection != 0 && mSgoOtaControl != null) {
                sb.append(" ").append(mSgoOtaControl);
                if (mSgoDirection == 1) {
                    sb.append(" txPowerLevel=").append(String.format("0x%02X", mPgoTxPowerLevel));
                } else {
                    sb.append(" sgoRssi=").append(mSgoRssi)
                      .append(" lastRxCtrlEventCount=")
                      .append(String.format("0x%04X", mSgoLastRxCtrlEventCount));
                }
            }
            sb.append("\n  }");
            return sb.toString();
        }
    }
}
