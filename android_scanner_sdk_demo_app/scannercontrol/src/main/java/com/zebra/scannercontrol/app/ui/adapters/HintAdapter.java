package com.zebra.scannercontrol.app.ui.adapters;

import android.content.Context;
import android.widget.ArrayAdapter;

import com.zebra.scannercontrol.app.helpers.model.SSASymbologyType;

import java.util.List;

/**
 * Created by BPallewela on 11/29/2017.
 */

public class HintAdapter extends ArrayAdapter<SSASymbologyType> {

    public HintAdapter(Context theContext, List<SSASymbologyType> objects, int theLayoutResId) {
        super(theContext, theLayoutResId, objects);
    }

    @Override
    public int getCount() {
        return super.getCount();
    }
}
