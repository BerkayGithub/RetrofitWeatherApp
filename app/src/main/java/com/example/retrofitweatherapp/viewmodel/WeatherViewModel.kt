package com.example.retrofitweatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retrofitweatherapp.api.Constants
import com.example.retrofitweatherapp.api.NetworkResponse
import com.example.retrofitweatherapp.api.RetrofitInstance
import com.example.retrofitweatherapp.response.WeatherModel
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel(){

    private val weatherApi = RetrofitInstance.weatherApi

    private val _weatherResult = MutableLiveData<NetworkResponse<WeatherModel>>()
    val weatherResult : LiveData<NetworkResponse<WeatherModel>> = _weatherResult

    fun getData(city: String){
        _weatherResult.value = NetworkResponse.Loading
        viewModelScope.launch {
            val response = weatherApi.getWeather(
                apikey = Constants.apiKey,
                city = city
            )
            try {
                if (response.isSuccessful){
                    response.body()?.apply {
                        _weatherResult.value = NetworkResponse.Success(this)
                    }
                }else{
                    response.errorBody()?.apply {
                        _weatherResult.value = NetworkResponse.Error("Failed to get weather info")
                    }
                }
            } catch (e: Exception) {
                _weatherResult.value = NetworkResponse.Error("An exception occured")
            }
        }
    }
}