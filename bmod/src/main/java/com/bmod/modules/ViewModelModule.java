package com.bmod.modules;

import com.bmod.BModClient;

/**
 * ViewModel – pozwala przesuwać model ręki/przedmiotu w widoku pierwszoosobowym.
 * Wartości są używane przez GameRendererMixin.
 */
public class ViewModelModule {

    private boolean enabled;

    // Main hand offsets
    public float mainX, mainY, mainZ;
    // Off hand offsets
    public float offX, offY, offZ;

    public ViewModelModule() {
        this.enabled = BModClient.config.viewModelEnabled;
        this.mainX = BModClient.config.vmMainX;
        this.mainY = BModClient.config.vmMainY;
        this.mainZ = BModClient.config.vmMainZ;
        this.offX  = BModClient.config.vmOffX;
        this.offY  = BModClient.config.vmOffY;
        this.offZ  = BModClient.config.vmOffZ;
    }

    public void toggle() {
        enabled = !enabled;
        BModClient.config.viewModelEnabled = enabled;
        BModClient.config.save();
    }

    public void setMainHand(float x, float y, float z) {
        mainX = x; mainY = y; mainZ = z;
        BModClient.config.vmMainX = x;
        BModClient.config.vmMainY = y;
        BModClient.config.vmMainZ = z;
        BModClient.config.save();
    }

    public void setOffHand(float x, float y, float z) {
        offX = x; offY = y; offZ = z;
        BModClient.config.vmOffX = x;
        BModClient.config.vmOffY = y;
        BModClient.config.vmOffZ = z;
        BModClient.config.save();
    }

    public boolean isEnabled() { return enabled; }
}
