package com.android.settings.gestures;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.core.lifecycle.LifecycleObserver;
import com.android.settingslib.core.lifecycle.events.OnStart;
import com.android.settingslib.core.lifecycle.events.OnStop;
import com.android.settingslib.widget.SelectorWithWidgetPreference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DoubleTapPowerForCustomAppPreferenceController extends BasePreferenceController
        implements LifecycleObserver, OnStart, OnStop {

    @Nullable private SelectorWithWidgetPreference mPreference;

    private final ContentObserver mSettingsObserver =
            new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange, @Nullable Uri uri) {
                    if (mPreference == null || uri == null) return;
                    updateState(mPreference);
                }
            };

    public DoubleTapPowerForCustomAppPreferenceController(
            @NonNull Context context, @NonNull String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        if (!DoubleTapPowerSettingsUtils.isMultiTargetDoubleTapPowerButtonGestureAvailable(mContext)) {
            return UNSUPPORTED_ON_DEVICE;
        }
        return DoubleTapPowerSettingsUtils.isDoubleTapPowerButtonGestureEnabled(mContext)
                ? AVAILABLE
                : DISABLED_DEPENDENT_SETTING;
    }

    @Override
    public void displayPreference(@NonNull PreferenceScreen screen) {
        super.displayPreference(screen);
        mPreference = screen.findPreference(getPreferenceKey());
    }

    @Override
    public void updateState(@NonNull Preference preference) {
        super.updateState(preference);
        preference.setEnabled(
                DoubleTapPowerSettingsUtils.isDoubleTapPowerButtonGestureEnabled(mContext));
        if (preference instanceof SelectorWithWidgetPreference) {
            ((SelectorWithWidgetPreference) preference).setChecked(
                    DoubleTapPowerSettingsUtils.isDoubleTapPowerButtonGestureForCustomAppEnabled(mContext));
        }
        CharSequence label = DoubleTapPowerSettingsUtils.getDoubleTapPowerCustomAppLabel(mContext);
        if (label != null) {
            preference.setSummary(label);
        } else {
            preference.setSummary(R.string.double_tap_power_custom_app_action_summary);
        }
    }

    @Override
    public boolean handlePreferenceTreeClick(@NonNull Preference preference) {
        if (!getPreferenceKey().equals(preference.getKey())) return false;
        showAppPickerDialog();
        return true;
    }

    private void showAppPickerDialog() {
        PackageManager pm = mContext.getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = pm.queryIntentActivities(mainIntent, 0);

        List<String[]> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : resolved) {
            if (ri.activityInfo == null) continue;
            String pkg = ri.activityInfo.packageName;
            if (seen.add(pkg)) {
                CharSequence lbl = ri.loadLabel(pm);
                apps.add(new String[] { lbl != null ? lbl.toString() : pkg, pkg });
            }
        }
        Collections.sort(apps, Comparator.comparing(a -> a[0].toLowerCase()));

        CharSequence[] labels = new CharSequence[apps.size()];
        for (int i = 0; i < apps.size(); i++) {
            labels[i] = apps.get(i)[0];
        }

        new AlertDialog.Builder(mContext)
                .setTitle(R.string.double_tap_power_custom_app_action_title)
                .setItems(labels, (dialog, which) -> {
                    String selectedPkg = apps.get(which)[1];
                    DoubleTapPowerSettingsUtils.setDoubleTapPowerCustomApp(mContext, selectedPkg);
                    DoubleTapPowerSettingsUtils.setDoubleTapPowerButtonForCustomApp(mContext);
                    if (mPreference != null) {
                        updateState(mPreference);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onStart() {
        DoubleTapPowerSettingsUtils.registerObserver(mContext, mSettingsObserver);
    }

    @Override
    public void onStop() {
        DoubleTapPowerSettingsUtils.unregisterObserver(mContext, mSettingsObserver);
    }
}
