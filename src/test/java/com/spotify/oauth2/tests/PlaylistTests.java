package com.spotify.oauth2.tests;

import com.spotify.oauth2.api.StatusCode;
import com.spotify.oauth2.api.applicationApi.PlaylistApi;
import com.spotify.oauth2.pojo.Error;
import com.spotify.oauth2.pojo.Playlist;
import com.spotify.oauth2.utils.DataLoader;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import static com.spotify.oauth2.utils.FakerUtils.generateDescription;
import static com.spotify.oauth2.utils.FakerUtils.generateName;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

@Epic("Spotify OAuth 2.0")
@Feature("Playlist API")
public class PlaylistTests extends BaseTest{
    @Step
    public Playlist playlistBuilder(String name, String description,boolean _public){
       return Playlist.builder().
                name(name).
                description(description)
                ._public(_public)
               .build();
    }
    @Step
    public void assertPlaylistEqual(Playlist responsePlaylist,Playlist requestPlaylist){
        assertThat(responsePlaylist.getName(),equalTo(requestPlaylist.getName()));
        assertThat(responsePlaylist.getDescription(),equalTo(responsePlaylist.getDescription()));
        assertThat(responsePlaylist.get_public(),equalTo(responsePlaylist.get_public()));
    }
    @Step
    public void assertStatusCode(int actualStatusCode,StatusCode statusCode){
        assertThat(actualStatusCode,equalTo(statusCode.code));
    }
    public void assertError(Error error,StatusCode statusCode){
        assertThat(error.getError().getStatus(),equalTo(statusCode.code));
        assertThat(error.getError().getMessage(),equalTo(statusCode.msg));
    }
    @Story("Crate a playlist")
    @Description("user should be able to create playlist")
    @Test(description = "should be able to create playlist")
    public void shouldBeAbleToCreateAPlaylist(){
        Playlist requestPlaylist = playlistBuilder(generateName(),generateDescription(),false);
        Response response =PlaylistApi.post(requestPlaylist);
        assertStatusCode(response.statusCode(), StatusCode.CODE_201);
        assertPlaylistEqual(response.as(Playlist.class),requestPlaylist);
    }
    @Story("Get a playlist")
    @Test
    public void shouldBeAbleToGetAPlaylist(){
        Playlist requestPlaylist = playlistBuilder("New Playlist","New playlist description",true);
        Response response =PlaylistApi.get(DataLoader.getInstance().getGetPlaylistId());
        assertStatusCode(response.statusCode(), StatusCode.CODE_200);
        assertPlaylistEqual(response.as(Playlist.class),requestPlaylist);
    }
    @Story("Update a playlist")
    @Test
    public void shouldBeAbleToUpdateAPlaylist(){
        Playlist requestPlaylist = playlistBuilder(generateName(),generateDescription(),false);
        Response response=PlaylistApi.put(DataLoader.getInstance().getUpdatePlaylistId(), requestPlaylist);
        assertStatusCode(response.statusCode(), StatusCode.CODE_200);
    }
    @Story("Should not able to Crate a playlist")
    @Test
    public void shouldNotBeAbleToCreateAPlaylistWithoutName(){
        Playlist requestPlaylist = playlistBuilder("",generateDescription(),false);
        Response response=PlaylistApi.post(requestPlaylist);
        assertStatusCode(response.statusCode(), StatusCode.CODE_400);
        assertError(response.as(Error.class),StatusCode.CODE_400);
    }
    @Story("Should not able to Crate a playlist")
    @Test
    public void shouldNotBeAbleToCreatePlaylistWithExpiredToken(){
        String invalid_token = "12345";
        Playlist requestPlaylist = playlistBuilder(generateName(),generateDescription(),false);
        Response response = PlaylistApi.post(invalid_token,requestPlaylist);
        assertStatusCode(response.statusCode(), StatusCode.CODE_401);
        assertError(response.as(Error.class),StatusCode.CODE_401);
        }
}
