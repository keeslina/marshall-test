package android.databinding;

import android.view.View;
import com.apps_lib.multiroom.databinding.ActivityEmbeddedWebViewBinding;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidAuthChooserBinding;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidBinding;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidEncChooserBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupFailedBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupFinalizingBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupFriendlyNameBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupPresetsChooseTypeBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupPresetsFinalBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupSuccessBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupUpdateBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupWifiBinding;
import com.apps_lib.multiroom.databinding.ActivitySetupWifiPasswordBinding;
import com.apps_lib.multiroom.databinding.ActivityTroubleshootingBinding;
import com.apps_lib.multiroom.databinding.FragmentSetupTutorialCloudBinding;
import com.apps_lib.multiroom.databinding.FragmentSetupTutorialGoogleCastBinding;
import com.apps_lib.multiroom.databinding.FragmentSetupTutorialInternetRadioBinding;
import com.apps_lib.multiroom.databinding.FragmentSetupTutorialSoloMultiBinding;
import com.apps_lib.multiroom.databinding.ListItemBrowseIrBinding;
import com.apps_lib.multiroom.databinding.ListItemVolumeMasterBinding;
import com.apps_lib.multiroom.databinding.ListItemVolumeSpeakerBinding;
import com.apps_lib.multiroom.databinding.SideKeyVolumeDialogBinding;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityAboutScreenBinding;
import com.zoundindustries.marshall.databinding.ActivityAppsAirplayBinding;
import com.zoundindustries.marshall.databinding.ActivityAppsGoogleCastBinding;
import com.zoundindustries.marshall.databinding.ActivityAppsSpotifyBinding;
import com.zoundindustries.marshall.databinding.ActivityBrowseIrBinding;
import com.zoundindustries.marshall.databinding.ActivityContactBinding;
import com.zoundindustries.marshall.databinding.ActivityEndUserLicenceBinding;
import com.zoundindustries.marshall.databinding.ActivityFreeAndOpenSourceSoftwareBinding;
import com.zoundindustries.marshall.databinding.ActivityHelpBinding;
import com.zoundindustries.marshall.databinding.ActivityIntroductionBinding;
import com.zoundindustries.marshall.databinding.ActivityLedAdjusterBinding;
import com.zoundindustries.marshall.databinding.ActivityMultiSpeakersMenuBinding;
import com.zoundindustries.marshall.databinding.ActivityNowPlayingBinding;
import com.zoundindustries.marshall.databinding.ActivityOnlineManualBinding;
import com.zoundindustries.marshall.databinding.ActivityPresentationBinding;
import com.zoundindustries.marshall.databinding.ActivityPresetsAddingFailedBinding;
import com.zoundindustries.marshall.databinding.ActivityQuickGuideBinding;
import com.zoundindustries.marshall.databinding.ActivityReplacePresetsBinding;
import com.zoundindustries.marshall.databinding.ActivitySettingsAboutSpeakerBinding;
import com.zoundindustries.marshall.databinding.ActivitySettingsBinding;
import com.zoundindustries.marshall.databinding.ActivitySettingsSpeakerBinding;
import com.zoundindustries.marshall.databinding.ActivitySettingsSpeakerListBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupFinalBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsChooseTypeMarshallBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsListBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsSetBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupSpotifyAuthenticationBinding;
import com.zoundindustries.marshall.databinding.ActivitySetupSpotifyLinkingSuccessBinding;
import com.zoundindustries.marshall.databinding.ActivitySoundsBinding;
import com.zoundindustries.marshall.databinding.ActivitySourcesBinding;
import com.zoundindustries.marshall.databinding.ActivityStreamingQualityBinding;
import com.zoundindustries.marshall.databinding.ActivityUpdateBinding;
import com.zoundindustries.marshall.databinding.ActivityVolumeBinding;
import com.zoundindustries.marshall.databinding.FailedPresetDialogBinding;
import com.zoundindustries.marshall.databinding.FragmentMyHomeBinding;
import com.zoundindustries.marshall.databinding.FragmentNoConnectionBinding;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound1Binding;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound2Binding;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound3Binding;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound4Binding;
import com.zoundindustries.marshall.databinding.FragmentNoWifiBinding;
import com.zoundindustries.marshall.databinding.FragmentNowPlayingBinding;
import com.zoundindustries.marshall.databinding.FragmentNowPlayingFooterBinding;
import com.zoundindustries.marshall.databinding.FragmentOldUpdateWarningFragmentBinding;
import com.zoundindustries.marshall.databinding.FragmentPresetAddingFailedBinding;
import com.zoundindustries.marshall.databinding.FragmentScanExistingSpeakersBinding;
import com.zoundindustries.marshall.databinding.FragmentScanNewSpeakersBinding;
import com.zoundindustries.marshall.databinding.FragmentSourceAuxinBinding;
import com.zoundindustries.marshall.databinding.FragmentSourceBluetoothBinding;
import com.zoundindustries.marshall.databinding.FragmentSourceCloudBinding;
import com.zoundindustries.marshall.databinding.FragmentSourcePresetBinding;
import com.zoundindustries.marshall.databinding.FragmentSourceRcaBinding;
import com.zoundindustries.marshall.databinding.FragmentSpeakerUpdateNoteBinding;
import com.zoundindustries.marshall.databinding.FragmentUnlockedSpeakersBinding;
import com.zoundindustries.marshall.databinding.FragmentUpdate1Binding;
import com.zoundindustries.marshall.databinding.FragmentUpdate2Binding;
import com.zoundindustries.marshall.databinding.FragmentUpdate3Binding;
import com.zoundindustries.marshall.databinding.FragmentUpdate4Binding;
import com.zoundindustries.marshall.databinding.ListItemHomeSpeakerBinding;
import com.zoundindustries.marshall.databinding.ListItemSettingsActivitySoloMultiBinding;
import com.zoundindustries.marshall.databinding.ListItemSettingsSpeakersBinding;
import com.zoundindustries.marshall.databinding.ListItemVolumeScreenMasterBinding;
import com.zoundindustries.marshall.databinding.ListItemVolumeScreenSpeakerBinding;
import com.zoundindustries.marshall.databinding.UpdateScreenContent5Binding;

class DataBinderMapper {
    static final int TARGET_MIN_SDK = 15;

    public ViewDataBinding getDataBinder(DataBindingComponent bindingComponent, View view, int layoutId) {
        switch (layoutId) {
            case R.layout.activity_about_screen /*2131427355*/:
                return ActivityAboutScreenBinding.bind(view, bindingComponent);
            case R.layout.activity_apps_airplay /*2131427357*/:
                return ActivityAppsAirplayBinding.bind(view, bindingComponent);
            case R.layout.activity_apps_google_cast /*2131427358*/:
                return ActivityAppsGoogleCastBinding.bind(view, bindingComponent);
            case R.layout.activity_apps_spotify /*2131427359*/:
                return ActivityAppsSpotifyBinding.bind(view, bindingComponent);
            case R.layout.activity_browse_ir /*2131427360*/:
                return ActivityBrowseIrBinding.bind(view, bindingComponent);
            case R.layout.activity_contact /*2131427361*/:
                return ActivityContactBinding.bind(view, bindingComponent);
            case R.layout.activity_embedded_web_view /*2131427362*/:
                return ActivityEmbeddedWebViewBinding.bind(view, bindingComponent);
            case R.layout.activity_end_user_licence /*2131427363*/:
                return ActivityEndUserLicenceBinding.bind(view, bindingComponent);
            case R.layout.activity_free_and_open_source_software /*2131427364*/:
                return ActivityFreeAndOpenSourceSoftwareBinding.bind(view, bindingComponent);
            case R.layout.activity_help /*2131427365*/:
                return ActivityHelpBinding.bind(view, bindingComponent);
            case R.layout.activity_hidden_ssid /*2131427366*/:
                return ActivityHiddenSsidBinding.bind(view, bindingComponent);
            case R.layout.activity_hidden_ssid_auth_chooser /*2131427367*/:
                return ActivityHiddenSsidAuthChooserBinding.bind(view, bindingComponent);
            case R.layout.activity_hidden_ssid_enc_chooser /*2131427368*/:
                return ActivityHiddenSsidEncChooserBinding.bind(view, bindingComponent);
            case R.layout.activity_introduction /*2131427369*/:
                return ActivityIntroductionBinding.bind(view, bindingComponent);
            case R.layout.activity_led_adjuster /*2131427370*/:
                return ActivityLedAdjusterBinding.bind(view, bindingComponent);
            case R.layout.activity_multi_speakers_menu /*2131427371*/:
                return ActivityMultiSpeakersMenuBinding.bind(view, bindingComponent);
            case R.layout.activity_now_playing /*2131427373*/:
                return ActivityNowPlayingBinding.bind(view, bindingComponent);
            case R.layout.activity_online_manual /*2131427375*/:
                return ActivityOnlineManualBinding.bind(view, bindingComponent);
            case R.layout.activity_presentation /*2131427376*/:
                return ActivityPresentationBinding.bind(view, bindingComponent);
            case R.layout.activity_presets_adding_failed /*2131427377*/:
                return ActivityPresetsAddingFailedBinding.bind(view, bindingComponent);
            case R.layout.activity_quick_guide /*2131427378*/:
                return ActivityQuickGuideBinding.bind(view, bindingComponent);
            case R.layout.activity_replace_presets /*2131427379*/:
                return ActivityReplacePresetsBinding.bind(view, bindingComponent);
            case R.layout.activity_settings /*2131427381*/:
                return ActivitySettingsBinding.bind(view, bindingComponent);
            case R.layout.activity_settings_about_speaker /*2131427382*/:
                return ActivitySettingsAboutSpeakerBinding.bind(view, bindingComponent);
            case R.layout.activity_settings_speaker /*2131427383*/:
                return ActivitySettingsSpeakerBinding.bind(view, bindingComponent);
            case R.layout.activity_settings_speaker_list /*2131427384*/:
                return ActivitySettingsSpeakerListBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_failed /*2131427385*/:
                return ActivitySetupFailedBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_final /*2131427386*/:
                return ActivitySetupFinalBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_finalizing /*2131427387*/:
                return ActivitySetupFinalizingBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_friendly_name /*2131427388*/:
                return ActivitySetupFriendlyNameBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_presets_choose_type /*2131427389*/:
                return ActivitySetupPresetsChooseTypeBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_presets_choose_type_marshall /*2131427390*/:
                return ActivitySetupPresetsChooseTypeMarshallBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_presets_final /*2131427391*/:
                return ActivitySetupPresetsFinalBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_presets_list /*2131427392*/:
                return ActivitySetupPresetsListBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_presets_set /*2131427393*/:
                return ActivitySetupPresetsSetBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_spotify_authentication /*2131427394*/:
                return ActivitySetupSpotifyAuthenticationBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_spotify_linking_success /*2131427395*/:
                return ActivitySetupSpotifyLinkingSuccessBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_success /*2131427396*/:
                return ActivitySetupSuccessBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_update /*2131427398*/:
                return ActivitySetupUpdateBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_wifi /*2131427399*/:
                return ActivitySetupWifiBinding.bind(view, bindingComponent);
            case R.layout.activity_setup_wifi_password /*2131427400*/:
                return ActivitySetupWifiPasswordBinding.bind(view, bindingComponent);
            case R.layout.activity_sounds /*2131427401*/:
                return ActivitySoundsBinding.bind(view, bindingComponent);
            case R.layout.activity_sources /*2131427402*/:
                return ActivitySourcesBinding.bind(view, bindingComponent);
            case R.layout.activity_streaming_quality /*2131427403*/:
                return ActivityStreamingQualityBinding.bind(view, bindingComponent);
            case R.layout.activity_troubleshooting /*2131427404*/:
                return ActivityTroubleshootingBinding.bind(view, bindingComponent);
            case R.layout.activity_update /*2131427405*/:
                return ActivityUpdateBinding.bind(view, bindingComponent);
            case R.layout.activity_volume /*2131427407*/:
                return ActivityVolumeBinding.bind(view, bindingComponent);
            case R.layout.failed_preset_dialog /*2131427413*/:
                return FailedPresetDialogBinding.bind(view, bindingComponent);
            case R.layout.fragment_my_home /*2131427414*/:
                return FragmentMyHomeBinding.bind(view, bindingComponent);
            case R.layout.fragment_no_connection /*2131427415*/:
                return FragmentNoConnectionBinding.bind(view, bindingComponent);
            case R.layout.fragment_no_new_speaker_found_1 /*2131427416*/:
                return FragmentNoNewSpeakerFound1Binding.bind(view, bindingComponent);
            case R.layout.fragment_no_new_speaker_found_2 /*2131427417*/:
                return FragmentNoNewSpeakerFound2Binding.bind(view, bindingComponent);
            case R.layout.fragment_no_new_speaker_found_3 /*2131427418*/:
                return FragmentNoNewSpeakerFound3Binding.bind(view, bindingComponent);
            case R.layout.fragment_no_new_speaker_found_4 /*2131427419*/:
                return FragmentNoNewSpeakerFound4Binding.bind(view, bindingComponent);
            case R.layout.fragment_no_wifi /*2131427420*/:
                return FragmentNoWifiBinding.bind(view, bindingComponent);
            case R.layout.fragment_now_playing /*2131427421*/:
                return FragmentNowPlayingBinding.bind(view, bindingComponent);
            case R.layout.fragment_now_playing_footer /*2131427422*/:
                return FragmentNowPlayingFooterBinding.bind(view, bindingComponent);
            case R.layout.fragment_old_update_warning_fragment /*2131427423*/:
                return FragmentOldUpdateWarningFragmentBinding.bind(view, bindingComponent);
            case R.layout.fragment_preset_adding_failed /*2131427424*/:
                return FragmentPresetAddingFailedBinding.bind(view, bindingComponent);
            case R.layout.fragment_scan_existing_speakers /*2131427425*/:
                return FragmentScanExistingSpeakersBinding.bind(view, bindingComponent);
            case R.layout.fragment_scan_new_speakers /*2131427426*/:
                return FragmentScanNewSpeakersBinding.bind(view, bindingComponent);
            case R.layout.fragment_setup_tutorial_cloud /*2131427427*/:
                return FragmentSetupTutorialCloudBinding.bind(view, bindingComponent);
            case R.layout.fragment_setup_tutorial_google_cast /*2131427428*/:
                return FragmentSetupTutorialGoogleCastBinding.bind(view, bindingComponent);
            case R.layout.fragment_setup_tutorial_internet_radio /*2131427429*/:
                return FragmentSetupTutorialInternetRadioBinding.bind(view, bindingComponent);
            case R.layout.fragment_setup_tutorial_solo_multi /*2131427430*/:
                return FragmentSetupTutorialSoloMultiBinding.bind(view, bindingComponent);
            case R.layout.fragment_source_auxin /*2131427431*/:
                return FragmentSourceAuxinBinding.bind(view, bindingComponent);
            case R.layout.fragment_source_bluetooth /*2131427432*/:
                return FragmentSourceBluetoothBinding.bind(view, bindingComponent);
            case R.layout.fragment_source_cloud /*2131427433*/:
                return FragmentSourceCloudBinding.bind(view, bindingComponent);
            case R.layout.fragment_source_preset /*2131427434*/:
                return FragmentSourcePresetBinding.bind(view, bindingComponent);
            case R.layout.fragment_source_rca /*2131427435*/:
                return FragmentSourceRcaBinding.bind(view, bindingComponent);
            case R.layout.fragment_speaker_update_note /*2131427436*/:
                return FragmentSpeakerUpdateNoteBinding.bind(view, bindingComponent);
            case R.layout.fragment_unlocked_speakers /*2131427439*/:
                return FragmentUnlockedSpeakersBinding.bind(view, bindingComponent);
            case R.layout.fragment_update1 /*2131427440*/:
                return FragmentUpdate1Binding.bind(view, bindingComponent);
            case R.layout.fragment_update2 /*2131427441*/:
                return FragmentUpdate2Binding.bind(view, bindingComponent);
            case R.layout.fragment_update3 /*2131427442*/:
                return FragmentUpdate3Binding.bind(view, bindingComponent);
            case R.layout.fragment_update4 /*2131427443*/:
                return FragmentUpdate4Binding.bind(view, bindingComponent);
            case R.layout.list_item_browse_ir /*2131427446*/:
                return ListItemBrowseIrBinding.bind(view, bindingComponent);
            case R.layout.list_item_home_speaker /*2131427452*/:
                return ListItemHomeSpeakerBinding.bind(view, bindingComponent);
            case R.layout.list_item_settings_activity_solo_multi /*2131427457*/:
                return ListItemSettingsActivitySoloMultiBinding.bind(view, bindingComponent);
            case R.layout.list_item_settings_speakers /*2131427459*/:
                return ListItemSettingsSpeakersBinding.bind(view, bindingComponent);
            case R.layout.list_item_volume_master /*2131427461*/:
                return ListItemVolumeMasterBinding.bind(view, bindingComponent);
            case R.layout.list_item_volume_screen_master /*2131427462*/:
                return ListItemVolumeScreenMasterBinding.bind(view, bindingComponent);
            case R.layout.list_item_volume_screen_speaker /*2131427463*/:
                return ListItemVolumeScreenSpeakerBinding.bind(view, bindingComponent);
            case R.layout.list_item_volume_speaker /*2131427464*/:
                return ListItemVolumeSpeakerBinding.bind(view, bindingComponent);
            case R.layout.side_key_volume_dialog /*2131427486*/:
                return SideKeyVolumeDialogBinding.bind(view, bindingComponent);
            case R.layout.update_screen_content_5 /*2131427497*/:
                return UpdateScreenContent5Binding.bind(view, bindingComponent);
            default:
                return null;
        }
    }

    /* access modifiers changed from: package-private */
    public ViewDataBinding getDataBinder(DataBindingComponent bindingComponent, View[] views, int layoutId) {
        return null;
    }

    /* access modifiers changed from: package-private */
    public int getLayoutId(String tag) {
        if (tag == null) {
            return 0;
        }
        switch (tag.hashCode()) {
            case -2083390676:
                if (tag.equals("layout/activity_led_adjuster_0")) {
                    return R.layout.activity_led_adjuster;
                }
                return 0;
            case -2078558884:
                if (tag.equals("layout/fragment_scan_new_speakers_0")) {
                    return R.layout.fragment_scan_new_speakers;
                }
                return 0;
            case -2037348815:
                if (tag.equals("layout/fragment_setup_tutorial_cloud_0")) {
                    return R.layout.fragment_setup_tutorial_cloud;
                }
                return 0;
            case -2035567141:
                if (tag.equals("layout/list_item_volume_speaker_0")) {
                    return R.layout.list_item_volume_speaker;
                }
                return 0;
            case -1974436753:
                if (tag.equals("layout/activity_setup_presets_final_0")) {
                    return R.layout.activity_setup_presets_final;
                }
                return 0;
            case -1894188836:
                if (tag.equals("layout/failed_preset_dialog_0")) {
                    return R.layout.failed_preset_dialog;
                }
                return 0;
            case -1885803653:
                if (tag.equals("layout/activity_setup_failed_0")) {
                    return R.layout.activity_setup_failed;
                }
                return 0;
            case -1710672850:
                if (tag.equals("layout/list_item_settings_activity_solo_multi_0")) {
                    return R.layout.list_item_settings_activity_solo_multi;
                }
                return 0;
            case -1656432691:
                if (tag.equals("layout/activity_hidden_ssid_enc_chooser_0")) {
                    return R.layout.activity_hidden_ssid_enc_chooser;
                }
                return 0;
            case -1490070726:
                if (tag.equals("layout/activity_setup_final_0")) {
                    return R.layout.activity_setup_final;
                }
                return 0;
            case -1277223161:
                if (tag.equals("layout/activity_setup_presets_list_0")) {
                    return R.layout.activity_setup_presets_list;
                }
                return 0;
            case -1238655737:
                if (tag.equals("layout/activity_setup_update_0")) {
                    return R.layout.activity_setup_update;
                }
                return 0;
            case -1229902390:
                if (tag.equals("layout/fragment_source_preset_0")) {
                    return R.layout.fragment_source_preset;
                }
                return 0;
            case -1143223865:
                if (tag.equals("layout/activity_setup_success_0")) {
                    return R.layout.activity_setup_success;
                }
                return 0;
            case -1079330036:
                if (tag.equals("layout/fragment_now_playing_0")) {
                    return R.layout.fragment_now_playing;
                }
                return 0;
            case -965358818:
                if (tag.equals("layout/update_screen_content_5_0")) {
                    return R.layout.update_screen_content_5;
                }
                return 0;
            case -856519645:
                if (tag.equals("layout/fragment_no_connection_0")) {
                    return R.layout.fragment_no_connection;
                }
                return 0;
            case -794464660:
                if (tag.equals("layout/fragment_source_cloud_0")) {
                    return R.layout.fragment_source_cloud;
                }
                return 0;
            case -773304405:
                if (tag.equals("layout/activity_setup_spotify_linking_success_0")) {
                    return R.layout.activity_setup_spotify_linking_success;
                }
                return 0;
            case -675163196:
                if (tag.equals("layout/activity_browse_ir_0")) {
                    return R.layout.activity_browse_ir;
                }
                return 0;
            case -637064311:
                if (tag.equals("layout/activity_setup_wifi_password_0")) {
                    return R.layout.activity_setup_wifi_password;
                }
                return 0;
            case -634554248:
                if (tag.equals("layout/activity_online_manual_0")) {
                    return R.layout.activity_online_manual;
                }
                return 0;
            case -567097947:
                if (tag.equals("layout/fragment_source_bluetooth_0")) {
                    return R.layout.fragment_source_bluetooth;
                }
                return 0;
            case -501880422:
                if (tag.equals("layout/fragment_no_wifi_0")) {
                    return R.layout.fragment_no_wifi;
                }
                return 0;
            case -460932970:
                if (tag.equals("layout/activity_introduction_0")) {
                    return R.layout.activity_introduction;
                }
                return 0;
            case -428097102:
                if (tag.equals("layout/fragment_no_new_speaker_found_1_0")) {
                    return R.layout.fragment_no_new_speaker_found_1;
                }
                return 0;
            case -428096141:
                if (tag.equals("layout/fragment_no_new_speaker_found_2_0")) {
                    return R.layout.fragment_no_new_speaker_found_2;
                }
                return 0;
            case -428095180:
                if (tag.equals("layout/fragment_no_new_speaker_found_3_0")) {
                    return R.layout.fragment_no_new_speaker_found_3;
                }
                return 0;
            case -428094219:
                if (tag.equals("layout/fragment_no_new_speaker_found_4_0")) {
                    return R.layout.fragment_no_new_speaker_found_4;
                }
                return 0;
            case -415786017:
                if (tag.equals("layout/activity_settings_0")) {
                    return R.layout.activity_settings;
                }
                return 0;
            case -387034815:
                if (tag.equals("layout/fragment_setup_tutorial_google_cast_0")) {
                    return R.layout.fragment_setup_tutorial_google_cast;
                }
                return 0;
            case -370723027:
                if (tag.equals("layout/activity_settings_about_speaker_0")) {
                    return R.layout.activity_settings_about_speaker;
                }
                return 0;
            case -326204610:
                if (tag.equals("layout/activity_sources_0")) {
                    return R.layout.activity_sources;
                }
                return 0;
            case -293079530:
                if (tag.equals("layout/fragment_preset_adding_failed_0")) {
                    return R.layout.fragment_preset_adding_failed;
                }
                return 0;
            case -113470016:
                if (tag.equals("layout/activity_settings_speaker_list_0")) {
                    return R.layout.activity_settings_speaker_list;
                }
                return 0;
            case -48332063:
                if (tag.equals("layout/fragment_scan_existing_speakers_0")) {
                    return R.layout.fragment_scan_existing_speakers;
                }
                return 0;
            case 64903419:
                if (tag.equals("layout/side_key_volume_dialog_0")) {
                    return R.layout.side_key_volume_dialog;
                }
                return 0;
            case 95604344:
                if (tag.equals("layout/fragment_old_update_warning_fragment_0")) {
                    return R.layout.fragment_old_update_warning_fragment;
                }
                return 0;
            case 126418345:
                if (tag.equals("layout/activity_apps_spotify_0")) {
                    return R.layout.activity_apps_spotify;
                }
                return 0;
            case 195519446:
                if (tag.equals("layout/activity_presets_adding_failed_0")) {
                    return R.layout.activity_presets_adding_failed;
                }
                return 0;
            case 268231643:
                if (tag.equals("layout/activity_setup_spotify_authentication_0")) {
                    return R.layout.activity_setup_spotify_authentication;
                }
                return 0;
            case 284392701:
                if (tag.equals("layout/activity_help_0")) {
                    return R.layout.activity_help;
                }
                return 0;
            case 291617263:
                if (tag.equals("layout/fragment_speaker_update_note_0")) {
                    return R.layout.fragment_speaker_update_note;
                }
                return 0;
            case 312159229:
                if (tag.equals("layout/activity_end_user_licence_0")) {
                    return R.layout.activity_end_user_licence;
                }
                return 0;
            case 369819312:
                if (tag.equals("layout/activity_quick_guide_0")) {
                    return R.layout.activity_quick_guide;
                }
                return 0;
            case 398803377:
                if (tag.equals("layout/list_item_volume_screen_master_0")) {
                    return R.layout.list_item_volume_screen_master;
                }
                return 0;
            case 413516441:
                if (tag.equals("layout/activity_setup_finalizing_0")) {
                    return R.layout.activity_setup_finalizing;
                }
                return 0;
            case 439918135:
                if (tag.equals("layout/fragment_unlocked_speakers_0")) {
                    return R.layout.fragment_unlocked_speakers;
                }
                return 0;
            case 466829515:
                if (tag.equals("layout/activity_embedded_web_view_0")) {
                    return R.layout.activity_embedded_web_view;
                }
                return 0;
            case 535576005:
                if (tag.equals("layout/activity_update_0")) {
                    return R.layout.activity_update;
                }
                return 0;
            case 549454427:
                if (tag.equals("layout/activity_setup_presets_choose_type_0")) {
                    return R.layout.activity_setup_presets_choose_type;
                }
                return 0;
            case 568648863:
                if (tag.equals("layout/activity_settings_speaker_0")) {
                    return R.layout.activity_settings_speaker;
                }
                return 0;
            case 616193072:
                if (tag.equals("layout/fragment_now_playing_footer_0")) {
                    return R.layout.fragment_now_playing_footer;
                }
                return 0;
            case 711268655:
                if (tag.equals("layout/activity_replace_presets_0")) {
                    return R.layout.activity_replace_presets;
                }
                return 0;
            case 756721105:
                if (tag.equals("layout/list_item_settings_speakers_0")) {
                    return R.layout.list_item_settings_speakers;
                }
                return 0;
            case 882019919:
                if (tag.equals("layout/activity_hidden_ssid_auth_chooser_0")) {
                    return R.layout.activity_hidden_ssid_auth_chooser;
                }
                return 0;
            case 955657088:
                if (tag.equals("layout/activity_sounds_0")) {
                    return R.layout.activity_sounds;
                }
                return 0;
            case 961057190:
                if (tag.equals("layout/activity_contact_0")) {
                    return R.layout.activity_contact;
                }
                return 0;
            case 967437896:
                if (tag.equals("layout/list_item_volume_master_0")) {
                    return R.layout.list_item_volume_master;
                }
                return 0;
            case 983457987:
                if (tag.equals("layout/fragment_setup_tutorial_internet_radio_0")) {
                    return R.layout.fragment_setup_tutorial_internet_radio;
                }
                return 0;
            case 996435471:
                if (tag.equals("layout/fragment_update1_0")) {
                    return R.layout.fragment_update1;
                }
                return 0;
            case 996436432:
                if (tag.equals("layout/fragment_update2_0")) {
                    return R.layout.fragment_update2;
                }
                return 0;
            case 996437393:
                if (tag.equals("layout/fragment_update3_0")) {
                    return R.layout.fragment_update3;
                }
                return 0;
            case 996438354:
                if (tag.equals("layout/fragment_update4_0")) {
                    return R.layout.fragment_update4;
                }
                return 0;
            case 1042154848:
                if (tag.equals("layout/list_item_home_speaker_0")) {
                    return R.layout.list_item_home_speaker;
                }
                return 0;
            case 1080013556:
                if (tag.equals("layout/activity_setup_presets_choose_type_marshall_0")) {
                    return R.layout.activity_setup_presets_choose_type_marshall;
                }
                return 0;
            case 1130116761:
                if (tag.equals("layout/fragment_my_home_0")) {
                    return R.layout.fragment_my_home;
                }
                return 0;
            case 1193624671:
                if (tag.equals("layout/list_item_browse_ir_0")) {
                    return R.layout.list_item_browse_ir;
                }
                return 0;
            case 1280970970:
                if (tag.equals("layout/activity_about_screen_0")) {
                    return R.layout.activity_about_screen;
                }
                return 0;
            case 1289366687:
                if (tag.equals("layout/fragment_setup_tutorial_solo_multi_0")) {
                    return R.layout.fragment_setup_tutorial_solo_multi;
                }
                return 0;
            case 1433968630:
                if (tag.equals("layout/activity_hidden_ssid_0")) {
                    return R.layout.activity_hidden_ssid;
                }
                return 0;
            case 1504842848:
                if (tag.equals("layout/activity_troubleshooting_0")) {
                    return R.layout.activity_troubleshooting;
                }
                return 0;
            case 1530896278:
                if (tag.equals("layout/activity_presentation_0")) {
                    return R.layout.activity_presentation;
                }
                return 0;
            case 1536705901:
                if (tag.equals("layout/activity_apps_airplay_0")) {
                    return R.layout.activity_apps_airplay;
                }
                return 0;
            case 1539658420:
                if (tag.equals("layout/activity_apps_google_cast_0")) {
                    return R.layout.activity_apps_google_cast;
                }
                return 0;
            case 1545062122:
                if (tag.equals("layout/activity_multi_speakers_menu_0")) {
                    return R.layout.activity_multi_speakers_menu;
                }
                return 0;
            case 1599334215:
                if (tag.equals("layout/fragment_source_rca_0")) {
                    return R.layout.fragment_source_rca;
                }
                return 0;
            case 1638177750:
                if (tag.equals("layout/activity_volume_0")) {
                    return R.layout.activity_volume;
                }
                return 0;
            case 1645274659:
                if (tag.equals("layout/activity_setup_friendly_name_0")) {
                    return R.layout.activity_setup_friendly_name;
                }
                return 0;
            case 1685323667:
                if (tag.equals("layout/activity_setup_wifi_0")) {
                    return R.layout.activity_setup_wifi;
                }
                return 0;
            case 1693192587:
                if (tag.equals("layout/activity_now_playing_0")) {
                    return R.layout.activity_now_playing;
                }
                return 0;
            case 1765948599:
                if (tag.equals("layout/activity_free_and_open_source_software_0")) {
                    return R.layout.activity_free_and_open_source_software;
                }
                return 0;
            case 1766260315:
                if (tag.equals("layout/activity_setup_presets_set_0")) {
                    return R.layout.activity_setup_presets_set;
                }
                return 0;
            case 1811599250:
                if (tag.equals("layout/list_item_volume_screen_speaker_0")) {
                    return R.layout.list_item_volume_screen_speaker;
                }
                return 0;
            case 1910992104:
                if (tag.equals("layout/activity_streaming_quality_0")) {
                    return R.layout.activity_streaming_quality;
                }
                return 0;
            case 1991121440:
                if (tag.equals("layout/fragment_source_auxin_0")) {
                    return R.layout.fragment_source_auxin;
                }
                return 0;
            default:
                return 0;
        }
    }

    /* access modifiers changed from: package-private */
    public String convertBrIdToString(int id) {
        if (id < 0 || id >= InnerBrLookup.sKeys.length) {
            return null;
        }
        return InnerBrLookup.sKeys[id];
    }

    private static class InnerBrLookup {
        static String[] sKeys = {"_all", "radioName", "scanExistingSpeakersVM", "speakerName", "viewModel"};

        private InnerBrLookup() {
        }
    }
}
