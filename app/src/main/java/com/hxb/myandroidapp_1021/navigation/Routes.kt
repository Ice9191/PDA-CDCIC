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
data class ReturnScan(val orderNo: String)

@Serializable
data object OtherPickingList

@Serializable
data class OtherPickingScan(val orderNo: String)

@Serializable
data object OtherPutawayList

@Serializable
data class OtherPutawayScan(val orderNo: String)

@Serializable
data object TempBorrow

@Serializable
data object TempBorrowList

@Serializable
data object TempBorrowSearchTools

@Serializable
data class TempBorrowConfirm(val orderNo: String)

@Serializable
data object TempReturn

@Serializable
data class TempReturnConfirm(val orderNo: String)

@Serializable
data object OverdueAlertList

@Serializable
data object StockDetailList
