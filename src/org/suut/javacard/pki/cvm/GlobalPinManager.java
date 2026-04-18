package org.suut.javacard.pki.cvm;

import javacard.framework.APDU;
import javacard.framework.Applet;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;

import org.globalplatform.GPSystem;
import org.globalplatform.CVM;
import org.globalplatform.Application;


public class GlobalPinManager extends Applet implements Application {
    private static final byte PRIV_CVM_MANAGEMENT = 0x02;
    private static final byte MIN_PIN_LENGTH = 4;

    public static void install(byte[] array, short offset, byte length) throws ISOException {
        // Check that we have the right permissions

        byte Li = array[offset];
        byte Lc = array[(short)(offset+Li+1)];
        byte La = array[(short)(offset+Li+Lc+2)];

        if (Lc < 1) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        boolean hasCVMManagementPrivilege = ((array[(short)(offset + Li + 2)] & PRIV_CVM_MANAGEMENT) != 0x00);
     
        if (!hasCVMManagementPrivilege) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }

        GlobalPinManager applet = new GlobalPinManager();
        applet.register();
    }

    protected GlobalPinManager() {
    }

    public boolean select() {
        return false; // we can't be selected
    }

    /**
     * This method is called with doing a STORE DATA from the associated security domain, for instance
     * to set the pin to 123456 in hex format with 3 tries:
     * gp --personalize FF43564D204D616E6167657201 --store-data 0603313233343536 -dv
     */
    public void processData(byte[] buffer, short offset, short length) {
        // Get the global PIN from the data
        if (length < 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        byte pinLength = buffer[offset];
        byte pinTries = buffer[(short)(offset+1)];

        if ((short)(pinLength + 2) != length ||
                pinLength < MIN_PIN_LENGTH) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        CVM cvm = GPSystem.getCVM(GPSystem.CVM_GLOBAL_PIN);

        if (cvm == null) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }

        try {
            if (!cvm.setTryLimit(pinTries)) {
                ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
            }

            if (!cvm.update(buffer, (short)(offset + 2), pinLength, CVM.FORMAT_HEX)) {
                ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
            }

            if (!cvm.isActive()) {
                ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
            }
        } catch (Throwable e) {
            cvm.blockState();
            throw e;
        }
    }

    public void process(APDU apdu) throws ISOException {
        ISOException.throwIt(ISO7816.SW_FILE_NOT_FOUND);
    }
}
