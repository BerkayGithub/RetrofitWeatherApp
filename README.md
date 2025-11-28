# RetrofitWeatherApp

An android jetpack, weather application made using REST API and Retrofit library.

## Retrofit

A third party library that makes data exchange between the app and the API easier.

In order to use Retrofit in project, we will first need to add dependencies to our project

build.gradle.kts(Module app)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)

Then we create data classes to represent objects that the API returns

Condition.kt

    data class Condition(
    //Attributes
    )

Current.kt

    data class Current(
    //Attributes
    )

Location.kt

    data class Location(
    //Attributes
    )
    
WeatherModel.kt

    data class WeatherModel(
    val current: Current,
    val location: Location
    )

Now we can set up Retrofit

WeatherApi.kt

    interface WeatherApi {
        @GET("/v1/current.json")
        suspend fun getWeather(
            @Query("key") apikey : String,
            @Query("q") city : String
        ) : Response<WeatherModel>
    }

RetrofitInstance.kt

    object RetrofitInstance{

        private const val BASE_URL = "https://api.weatherapi.com"
    
        private fun getInstance() : Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
    
        val weatherApi : WeatherApi = getInstance().create(WeatherApi::class.java)

    }

NetworkResponse.kt

    sealed class NetworkResponse<out T>{
        data class Success<out T>(val data : T): NetworkResponse<T>()
        data class Error(val errorMessage : String): NetworkResponse<Nothing>()
        object Loading: NetworkResponse<Nothing>()
    }

Once the retrofit is set up, API calls can be made

WeatherViewmodel.kt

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

## Observing State/LiveData

Below lines are for observe view model live data state from UI page

build.gradle.kts

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.runtime.livedata)

WeatherPage.kt

    var city by remember {
        mutableStateOf("")
    }

    val weatherResult = weatherViewModel.weatherResult.observeAsState()

    //Between lines
    OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = city,
            label = { Text("Search for any location") },
            onValueChange = {
                city = it
            }
        )
        IconButton(onClick = {
            weatherViewModel.getData(city)
            keyboardController?.hide()
        }) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search for any location"
            )
        }

        when(val result = weatherResult.value){
        is NetworkResponse.Error -> {
            Text(result.errorMessage)
        }
        NetworkResponse.Loading -> CircularProgressIndicator()
        is NetworkResponse.Success<*> -> {
            WeatherDetail(result.data as WeatherModel)
        }
        null -> {}
    }

## AsyncImage(Loading Image from internet)

AsyncImage is a Composable that provides a way to load an image from internet and display it in our app. We need coil libraries to use it our app.

build.gradle.kts

    implementation("io.coil-kt.coil3:coil-compose:3.0.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.0")

WeatherPage.kt

    AsyncImage(
        modifier = Modifier.size(128.dp),
        model = "https:${data.current.condition.icon}".replace("64x64", "128x128"),
        contentDescription = "Condition icon"
    )
