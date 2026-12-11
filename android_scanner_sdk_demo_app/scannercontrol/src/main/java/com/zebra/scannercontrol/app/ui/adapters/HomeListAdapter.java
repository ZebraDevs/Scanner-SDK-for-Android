package com.zebra.scannercontrol.app.ui.adapters;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ListHomeLayoutBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Adapter for the list view in HomeScreen.
 * Supports both:
 * - legacy static array construction
 * - MVVM usage via {@link #create(Activity, LiveData)} so rows react to ViewModel updates
 * Created by MFV347 on 6/24/2014.
 */
public class HomeListAdapter extends ArrayAdapter<String> {
    private final Activity context;
    private final List<String> items;
    @Nullable
    private final LiveData<List<String>> liveData;
    @Nullable
    private Observer<List<String>> liveDataObserver;

    public HomeListAdapter(Activity context, String[] items) {
        this(context, null, createInitialItems(items));
    }

    @NonNull
    private static List<String> createInitialItems(@Nullable String[] items) {
        if (items == null || items.length == 0) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(items));
    }

    private HomeListAdapter(@NonNull Activity context,
                            @Nullable LiveData<List<String>> liveData,
                            @NonNull List<String> initialItems) {
        super(context, R.layout.list_home_layout);
        this.context = context;
        this.items = initialItems;
        this.liveData = liveData;
    }

    @NonNull
    public static HomeListAdapter create(@NonNull Activity activity,
                                         @NonNull LiveData<List<String>> liveData) {
        HomeListAdapter adapter = new HomeListAdapter(activity, liveData, new ArrayList<>());
        adapter.bindLiveData();
        return adapter;
    }

    private void bindLiveData() {
        if (liveData == null) {
            return;
        }
        liveDataObserver = updatedItems -> {
            items.clear();
            if (updatedItems != null) {
                items.addAll(updatedItems);
            }
            notifyDataSetChanged();
        };
        liveData.observeForever(liveDataObserver);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ListHomeLayoutBinding binding;
        if (convertView == null) {
            LayoutInflater inflater = context.getLayoutInflater();
            binding = ListHomeLayoutBinding.inflate(inflater, parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ListHomeLayoutBinding) convertView.getTag();
        }

        binding.homeItemText.setText(items.get(position));
        return convertView;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Nullable
    @Override
    public String getItem(int position) {
        if (position < 0 || position >= items.size()) {
            return null;
        }
        return items.get(position);
    }

    public void cleanup() {
        if (liveData != null && liveDataObserver != null) {
            liveData.removeObserver(liveDataObserver);
            liveDataObserver = null;
        }
    }
}
