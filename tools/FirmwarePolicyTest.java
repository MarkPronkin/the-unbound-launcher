package dev.beampro.port;

public final class FirmwarePolicyTest {
    static int checks;
    static void require(boolean value,String detail){checks++;if(!value)throw new AssertionError(detail);}
    static FirmwarePolicy.Result oneSeries(int type, String software, String mcu, String dsp) {
        return FirmwarePolicy.check(type, component -> {
            switch (component) {
                case 6: return software;
                case 1: return mcu;
                case 3: return dsp;
                default: throw new AssertionError("Unexpected One-series component " + component);
            }
        });
    }

    static void checkOneSeriesReleases() {
        String software = "2.1.0.20261111160643", mcu = "15.1.03.714_20261119";
        String oneDsp = "15.A.00.069_20241211", proDsp = "15.A.01.103_20260710";
        for (int type : new int[]{6, 7, 9, 20}) {
            String dsp = type == 7 ? oneDsp : proDsp;
            String previousSoftware = type == 20 ? "2.0.0.20260920102250" : "1.9.1.20260914175625";
            String previousMcu = type == 20 ? "15.1.03.643_20261010" : "15.1.03.603_20260914";
            String previousDsp = type == 6 || type == 9 ? "15.A.01.097_20250430" : dsp;
            require(oneSeries(type, software, mcu, dsp).supported, "November stable release for model " + type);
            require(oneSeries(type, previousSoftware, previousMcu, previousDsp).supported, "Previous stable release for model " + type);
            require(!oneSeries(type, software, mcu, type == 7 ? proDsp : oneDsp).supported, "Reject another model's DSP");
            require(!oneSeries(type, software, previousMcu, previousDsp).supported, "Reject new software with old components");
            require(!oneSeries(type, previousSoftware, mcu, dsp).supported, "Reject old software with new components");
            if (!previousDsp.equals(dsp)) {
                require(!oneSeries(type, software, mcu, previousDsp).supported, "Reject the previous DSP on the new release");
            }
            FirmwarePolicy.Result beta = oneSeries(type, software + "-beta", mcu, dsp);
            require(!beta.supported && beta.recommended.equals(software + " · stable"), "Recommend the current release for unrecognized software");
        }
        require(!oneSeries(7, "2.0.0.20260920102250", "15.1.03.643_20261010", proDsp).supported,
                "The previous 1 Pro+ release does not apply to One");
    }

    public static void main(String[] args) {
        checkOneSeriesReleases();
        for(int type:new int[]{2,3,4,5,6,7,9,10,11,20,1003}) {
            FirmwarePolicy.Profile p=FirmwarePolicy.profile(type);
            int[] reads={0};
            FirmwarePolicy.Result r=FirmwarePolicy.check(type,c->{
                require(c==p.components[reads[0]],"Read components in the declared order");
                return p.versions[reads[0]++];
            });
            require(r.supported&&r.status==FirmwarePolicy.Status.SUPPORTED&&reads[0]==p.versions.length,"All recommended components match for model "+type);
            for(int mismatch=0;mismatch<p.components.length;mismatch++) {
                final int failed=mismatch;
                r=FirmwarePolicy.check(type,c->{
                    for(int i=0;i<p.components.length;i++)if(c==p.components[i])return i==failed?p.versions[i]+"-beta":p.versions[i];
                    throw new AssertionError("Unexpected component");
                });
                require(!r.supported&&r.status==FirmwarePolicy.Status.MISMATCH,"Reject a beta suffix on every component of model "+type);
            }
        }
        for(String bad:new String[]{"1.8.0.20260914175625","2.0.0.20260901182643","1.9.2.20260914175625",
                "1.9.1","1.9.1.20260914175626","1.9.1.20260914175625-rc1","stable","",null})
            require(!FirmwarePolicy.check(7,c->bad).supported,"Reject older, newer, beta, partial and unreadable software: "+bad);
        require(FirmwarePolicy.matches(" pilot_1.9.1.20260914175625.bin\u0000 ","1.9.1.20260914175625"),"Accept native padding and packaging wrappers");
        require(FirmwarePolicy.matches("15.1.03.603","15.1.03.603_20260914"),"Accept a reader that omits the packaging date");
        require(!FirmwarePolicy.matches("15.1.03.603_20260915","15.1.03.603_20260914"),"A different date is not silently ignored");
        require(!FirmwarePolicy.matches("15.1.03.603-beta","15.1.03.603_20260914"),"Do not erase prerelease suffixes");
        require(!FirmwarePolicy.check(7,c->{throw new java.io.IOException("unplugged");}).supported,"Read errors fail closed");
        require(FirmwarePolicy.check(6,c->null).status==FirmwarePolicy.Status.UNVERIFIED,"Missing firmware is unverified, not incompatible");
        require(FirmwarePolicy.check(6,c->" \u0000 ").status==FirmwarePolicy.Status.UNVERIFIED,"Empty padded firmware is unverified");
        require(FirmwarePolicy.unavailable(6,"Read timed out").status==FirmwarePolicy.Status.UNVERIFIED,"Timeout is unverified, not incompatible");
        FirmwarePolicy.Result partial=FirmwarePolicy.check(7,c->{if(c==6)return "1.9.1.20260914175625";throw new java.io.IOException("MCU unavailable");});
        require(partial.status==FirmwarePolicy.Status.UNVERIFIED&&partial.detected.equals("Not readable")&&partial.detail.contains("MCU"),"A later component read failure is not displayed as a matching software version");
        for(int type:new int[]{-1,0,1,8})require(!FirmwarePolicy.check(type,c->{throw new AssertionError("No blind commands for an unknown model");}).supported,"Unknown model has no automatic approval");
        FirmwarePolicy.Profile rog=FirmwarePolicy.profile(1003);
        require(rog.model.equals("ROG XREAL R1")&&rog.versions[0].equals("MCM103"),"R1 has its own ASUS glasses release, separate from the dock");
        for(String bad:new String[]{"MCM102","MCM104","MCM103-beta","15.1.03.603_20260914","",null})
            require(!FirmwarePolicy.check(1003,c->bad).supported,"Do not accept another release or One Pro firmware for R1: "+bad);
        FirmwarePolicy.Result r1=FirmwarePolicy.check(1003,c->c==1?"MCM103":c==6?"1.9.0.20260709183133":"15.A.01.097_20250430");
        require(r1.supported&&r1.detected.equals("MCM103")&&r1.updater.equals(FirmwarePolicy.ROG_UPDATER),"R1 reads all ASUS package components and links to ASUS");
        require(FirmwarePolicy.unavailable(1003,"Read timed out").updater.equals(FirmwarePolicy.ROG_UPDATER),"R1 read timeouts retain the ASUS updater");
        require(FirmwarePolicy.check(1003,c->{throw new java.io.IOException();}).updater.equals(FirmwarePolicy.ROG_UPDATER),"R1 read errors retain the ASUS updater");
        require(FirmwarePolicy.unavailable(6,"Read timed out").updater.equals(FirmwarePolicy.UPDATER),"XREAL models retain the XREAL updater");
        System.out.println("PASS firmware policy assertions: "+checks);
    }
}
