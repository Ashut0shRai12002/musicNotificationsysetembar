package com.example.spotifies.ApiService

import com.example.spotifies.data.local.entity.songData.SearchClass
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface ApiInterface {

    @Headers("x-rapidapi-key: 64067e0fefmsh982022b6d52b9c1p15a6c9jsndb4e78122e74" ,
        "x-rapidapi-host: deezerdevs-deezer.p.rapidapi.com")
    @GET("search")
    fun getData(@Query("q") query: String) : Call<SearchClass>

}