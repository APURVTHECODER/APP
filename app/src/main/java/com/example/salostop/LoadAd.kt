package com.example.salostop

//interface LoadAd {
//    fun loadAd()
//}
interface LoadAd {
    // Modify loadAd to accept a callback that will be triggered once the ad is finished
    fun loadAd(onAdCompleted: () -> Unit)
}
