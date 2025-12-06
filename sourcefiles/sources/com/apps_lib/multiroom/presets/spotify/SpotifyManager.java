package com.apps_lib.multiroom.presets.spotify;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.presets.IPresetArtworkUrlListener;
import com.apps_lib.multiroom.presets.IPresetTypeManager;
import com.apps_lib.multiroom.presets.IPresetsRetrieverListener;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseSpotifyLoggedInState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSpotifyLoggedInState;
import com.frontier_silicon.NetRemoteLib.Node.NodeSpotifyLoginUsingOauthToken;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.CommonPreferences;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.spotify.sdk.android.authentication.AuthenticationClient;
import io.fabric.sdk.android.services.network.HttpRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public class SpotifyManager implements IPresetTypeManager {
    private static SpotifyManager mInstance;
    private Context mContext;
    private SpotifyAuthenticator mSpotifyAuthenticator;
    /* access modifiers changed from: private */
    public SpotifyUserModel mUserModel;

    public interface ISpotifyArtistListener {
        void onArtistRetrieved(String str);
    }

    public interface ISpotifyPlaylistListener {
        void onPlaylistRetrieved(String str);
    }

    private SpotifyManager() {
    }

    public static SpotifyManager getInstance() {
        if (mInstance == null) {
            mInstance = new SpotifyManager();
        }
        return mInstance;
    }

    public void init(Context context, String redirectURL, String clientID, String serverEndpoint) {
        this.mContext = context;
        this.mSpotifyAuthenticator = new SpotifyAuthenticator();
        this.mSpotifyAuthenticator.init(redirectURL, clientID, serverEndpoint);
    }

    public SpotifyAuthenticator getSpotifyAuthenticator() {
        return this.mSpotifyAuthenticator;
    }

    public void getCurrentSpotifyUserInfo(final ISpotifyAccountListener listener) {
        doRequest("https://api.spotify.com/v1/me", new IHttpResponseListener() {
            public void onResponseReceived(String response) {
                if (!TextUtils.isEmpty(response)) {
                    SpotifyUserModel unused = SpotifyManager.this.mUserModel = new SpotifyUserModel();
                    boolean result = SpotifyManager.this.mUserModel.parseUserResponse(response);
                    boolean hasUserPremiumAccount = SpotifyManager.this.mUserModel.hasUserPremiumAccount();
                    SpotifyManager.this.checkPremiumAccount(hasUserPremiumAccount);
                    if (listener != null) {
                        listener.onUserAccountRetrieved(result, hasUserPremiumAccount);
                    }
                } else if (listener != null) {
                    listener.onUserAccountRetrieved(false, false);
                }
            }
        });
    }

    public String getAccountName() {
        if (this.mUserModel != null) {
            return this.mUserModel.getAccountName();
        }
        return null;
    }

    public void getSpotifyRecommendedPlaylistsAsync(final IPresetsRetrieverListener listener) {
        doRequest("https://exp.wg.spotify.com/v1/me/presets?format=blob&count=7&platform=speaker&partner=zound", new IHttpResponseListener() {
            public void onResponseReceived(String response) {
                List<PresetItemModel> playlists = SpotifyPlaylistJSONParser.getPlaylists(response);
                if (listener != null) {
                    listener.onPresetsRetrieved(playlists);
                }
            }
        });
    }

    private void retrievePlaylist(String userId, String playlistId, final ISpotifyPlaylistListener listener) {
        doRequest(("https://api.spotify.com/v1/users/" + userId + "/playlists/" + playlistId) + "?fields=href,name,owner,images", new IHttpResponseListener() {
            public void onResponseReceived(String response) {
                Log.i("SpotifyTest", "RESP: " + response);
                if (listener != null) {
                    listener.onPlaylistRetrieved(response);
                }
            }
        });
    }

    private void retrieveArtist(String artistId, final ISpotifyArtistListener listener) {
        doRequest(("https://api.spotify.com/v1/artists/" + artistId) + "?fields=href,name,owner,images", new IHttpResponseListener() {
            public void onResponseReceived(String response) {
                Log.i("SpotifyTest", "RESP: " + response);
                if (listener != null) {
                    listener.onArtistRetrieved(response);
                }
            }
        });
    }

    private List<PresetItemModel> filterSpotifyPresets(List<PresetItemModel> presetItemModels) {
        List<PresetItemModel> spotifyPresets = new ArrayList<>();
        for (int i = 0; i < presetItemModels.size(); i++) {
            PresetItemModel presetItemModel = presetItemModels.get(i);
            String presetType = presetItemModel.presetType.get();
            if (!TextUtils.isEmpty(presetType) && presetType.contentEquals(PresetTypeNames.Spotify)) {
                spotifyPresets.add(presetItemModel);
            }
        }
        return spotifyPresets;
    }

    private void doRequest(final String url, final IHttpResponseListener listener) {
        this.mSpotifyAuthenticator.getAccessTokenAsync(new IAccessTokenListener() {
            public void onAccessTokenRetrieved(String accessToken) {
                NetRemote.getOkHttpClient().newCall(new Request.Builder().url(url).header(HttpRequest.HEADER_AUTHORIZATION, accessToken).build()).enqueue(new Callback() {
                    public void onFailure(Call call, IOException e) {
                        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                            public void run() {
                                if (listener != null) {
                                    listener.onResponseReceived((String) null);
                                }
                            }
                        }, true);
                    }

                    public void onResponse(Call call, final Response response) throws IOException {
                        final String result = response.isSuccessful() ? response.body().string() : "";
                        response.close();
                        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                            public void run() {
                                if (response.isSuccessful()) {
                                    if (listener != null) {
                                        listener.onResponseReceived(result);
                                    }
                                } else if (listener != null) {
                                    listener.onResponseReceived((String) null);
                                }
                            }
                        }, true);
                    }
                });
            }
        });
    }

    public void retrieveArtworkUrlAsync(PresetItemModel presetItemModel, IPresetArtworkUrlListener listener) {
        if (TextUtils.isEmpty(presetItemModel.artworkUrl.get()) || presetItemModel.isCurrentPresetReplaced) {
            presetItemModel.isCurrentPresetReplaced = false;
            String url = CommonPreferences.getInstance().getString(presetItemModel.getKeyForUrl());
            if (!TextUtils.isEmpty(url)) {
                presetItemModel.artworkUrl.set(url);
                if (listener != null) {
                    listener.onArtworkUrlRetrieved(url);
                }
            } else if (presetItemModel.presetSubType.get() == PresetSubType.SpotifyPlaylist) {
                retrieveArtworkUrlFromPlaylist(presetItemModel, listener);
            } else if (presetItemModel.presetSubType.get() == PresetSubType.SpotifyArtist) {
                retrieveArtworkUrlFromArtist(presetItemModel);
            } else if (listener != null) {
                listener.onArtworkUrlRetrieved((String) null);
            }
        } else if (listener != null) {
            listener.onArtworkUrlRetrieved(presetItemModel.artworkUrl.get());
        }
    }

    private void retrieveArtworkUrlFromArtist(final PresetItemModel presetItemModel) {
        if (presetItemModel.artistId != null) {
            retrieveArtist(presetItemModel.artistId, new ISpotifyArtistListener() {
                public void onArtistRetrieved(String artistString) {
                    if (!TextUtils.isEmpty(artistString)) {
                        presetItemModel.artworkUrl.set(SpotifyPlaylistJSONParser.getImageUrlFromPlaylistObject(artistString));
                        CommonPreferences.getInstance().putString(presetItemModel.getKeyForUrl(), presetItemModel.artworkUrl.get());
                    }
                }
            });
        }
    }

    private void retrieveArtworkUrlFromPlaylist(final PresetItemModel presetItemModel, final IPresetArtworkUrlListener listener) {
        if (!TextUtils.isEmpty(presetItemModel.userId) && !TextUtils.isEmpty(presetItemModel.presetId)) {
            retrievePlaylist(presetItemModel.userId, presetItemModel.presetId, new ISpotifyPlaylistListener() {
                public void onPlaylistRetrieved(String playlistString) {
                    if (!TextUtils.isEmpty(playlistString)) {
                        String playlistArtworkUrl = SpotifyPlaylistJSONParser.getImageUrlFromPlaylistObject(playlistString);
                        presetItemModel.artworkUrl.set(playlistArtworkUrl);
                        CommonPreferences.getInstance().putString(presetItemModel.getKeyForUrl(), presetItemModel.artworkUrl.get());
                        if (listener != null) {
                            listener.onArtworkUrlRetrieved(playlistArtworkUrl);
                        }
                    }
                }
            });
        } else if (listener != null) {
            listener.onArtworkUrlRetrieved((String) null);
        }
    }

    public void sendAccessTokenToRadioIfNeededAsync(final Radio radio, final RadioNodeUtil.INodeSetResultListener listener) {
        final String accessToken = this.mSpotifyAuthenticator.getAccessToken();
        if (!TextUtils.isEmpty(accessToken)) {
            RadioNodeUtil.getNodeFromRadioAsync(radio, NodeSpotifyLoggedInState.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    NodeSpotifyLoggedInState nodeLoginState = (NodeSpotifyLoggedInState) node;
                    if (node == null) {
                        FsLogger.log("SpotifyManager: couldn't get NodeSpotifyLoggedInState");
                        listener.onNodeSetResult(false);
                    } else if (nodeLoginState.getValueEnum() == BaseSpotifyLoggedInState.Ord.LOGGED_IN) {
                        listener.onNodeSetResult(false);
                    } else {
                        RadioNodeUtil.setNodeToRadioAsync(radio, new NodeSpotifyLoginUsingOauthToken(accessToken), new RadioNodeUtil.INodeSetResultListener() {
                            public void onNodeSetResult(boolean success) {
                                listener.onNodeSetResult(success);
                            }
                        });
                    }
                }
            });
        }
    }

    public void checkPremiumAccount(boolean hasPremiumAccount) {
        if (!hasPremiumAccount) {
            AuthenticationClient.clearCookies(this.mContext);
            this.mSpotifyAuthenticator.dispose();
        }
    }

    public boolean checkIfSpotifyAppIsInstalled(Activity activity) {
        return ExternalAppsOpener.isAppInstalled(activity.getString(R.string.spotify_app_package_name), activity);
    }
}
