package com.zebra.scannercontrol.app.ui.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import android.util.SparseArray;
import android.view.ViewGroup;

import com.zebra.scannercontrol.app.ui.fragments.BarcodeFragment;
import com.zebra.scannercontrol.app.ui.fragments.AdvancedFragment;
import com.zebra.scannercontrol.app.ui.fragments.SettingsFragment;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.viewmodels.ActiveScannerViewModel;

import static com.zebra.scannercontrol.app.helpers.Constants.DEBUG_TYPE.TYPE_DEBUG;

/**
 * Pager adapter for the Active Scanner tabs.
 *
 * <p>MVVM design: all mutable state lives in {@link ActiveScannerViewModel}.
 * The adapter holds no static fields or business logic of its own.</p>
 */
@SuppressWarnings("deprecation") // FragmentStatePagerAdapter kept for ViewPager compatibility
public class ActiveScannerAdapter extends FragmentStatePagerAdapter {

    private static final int SETTINGS_TAB  = 0;
    private static final int DATA_VIEW_TAB = 1;
    private static final int ADVANCED_TAB  = 2;

    private final ActiveScannerViewModel viewModel;
    private final SparseArray<Fragment> registeredFragments = new SparseArray<>();

    /**
     * @param fm        FragmentManager from the host Activity.
     * @param viewModel Shared ViewModel that owns tab metadata and intent-handling state.
     */
    public ActiveScannerAdapter(@NonNull FragmentManager fm,
                                @NonNull ActiveScannerViewModel viewModel) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.viewModel = viewModel;
    }

    // -----------------------------------------------------------------------------------------
    // Tab titles (sourced from ViewModel — no hardcoded strings in the adapter)
    // -----------------------------------------------------------------------------------------

    @Override
    public CharSequence getPageTitle(int position) {
        return viewModel.getTabTitle(position);
    }

    // -----------------------------------------------------------------------------------------
    // Fragment creation
    // -----------------------------------------------------------------------------------------

    /**
     * Returns the Fragment for the requested tab position.
     * Intent-handling state is stored in the shared ViewModel and read directly
     * by {@link AdvancedFragment} — no injected Bundle arguments needed.
     */
    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case DATA_VIEW_TAB:
                Constants.logAsMessage(TYPE_DEBUG, getClass().getSimpleName(), "2nd Tab Selected");
                return BarcodeFragment.newInstance();
            case ADVANCED_TAB:
                Constants.logAsMessage(TYPE_DEBUG, getClass().getSimpleName(), "3rd Tab Selected");
                return AdvancedFragment.newInstance();
            default: // SETTINGS_TAB
                Constants.logAsMessage(TYPE_DEBUG, getClass().getSimpleName(), "1st Tab Selected");
                return SettingsFragment.newInstance();
        }
    }

    // -----------------------------------------------------------------------------------------
    // Count (sourced from ViewModel)
    // -----------------------------------------------------------------------------------------

    @Override
    public int getCount() {
        return viewModel.getTabCount();
    }

    // -----------------------------------------------------------------------------------------
    // Fragment registry (used by Activity to reach the barcode tab without downcasting)
    // -----------------------------------------------------------------------------------------

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
        registeredFragments.put(position, fragment);
        return fragment;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        registeredFragments.remove(position);
        super.destroyItem(container, position, object);
    }

    /** Returns the live Fragment instance for {@code position}, or {@code null} if not yet created. */
    @Nullable
    public Fragment getRegisteredFragment(int position) {
        return registeredFragments.get(position);
    }
}
