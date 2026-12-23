package com.hxb.myandroidapp_1021.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Dashboard

@Serializable
data object Login

@Serializable
data object ServerConfig

@Serializable
data object ScanConfig

@Serializable
data object PutawayList

@Serializable
data class PutawayConfirm(val orderNo: String)

@Serializable
data object PickingList

@Serializable
data class PickingScan(val orderNo: String)

@Serializable
data object ReturnList

@Serializable
data object ReturnScan

@Serializable
data object OtherPickingList

@Serializable
data object OtherPickingScan

@Serializable
data object OtherPutawayList

@Serializable
data object OtherPutawayScan

@Serializable
data object TempBorrow

@Serializable
data object TempBorrowSearchTools

@Serializable
data object TempBorrowConfirm

@Serializable
data object TempReturn

@Serializable
data object TempReturnConfirm

@Serializable
data object OverdueAlertList

@Serializable
data object StockDetailList
