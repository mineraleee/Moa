package com.example.moa.core.model

data class Bank(
    val code: String,
    val nameKo: String,
    val nameEn: String,
) {
    companion object {
        val SUPPORTED: List<Bank> = listOf(
            Bank("002", "KDB산업은행", "KDB Korea Development Bank"),
            Bank("003", "IBK기업은행", "IBK Industrial Bank of Korea"),
            Bank("004", "KB국민은행", "KB Kookmin Bank"),
            Bank("007", "Sh수협은행", "Sh Suhyup Bank"),
            Bank("011", "NH농협은행", "NH NongHyup Bank"),
            Bank("020", "우리은행", "Woori Bank"),
            Bank("023", "SC제일은행", "SC First Bank"),
            Bank("027", "한국씨티은행", "Citibank Korea"),
            Bank("031", "iM뱅크", "iM Bank"),
            Bank("032", "부산은행", "Busan Bank"),
            Bank("034", "광주은행", "Kwangju Bank"),
            Bank("035", "제주은행", "Jeju Bank"),
            Bank("037", "전북은행", "Jeonbuk Bank"),
            Bank("039", "경남은행", "Kyongnam Bank"),
            Bank("045", "새마을금고", "MG Saemaul Geumgo"),
            Bank("048", "신협", "Shinhyup"),
            Bank("071", "우체국", "Korea Post"),
            Bank("081", "하나은행", "Hana Bank"),
            Bank("088", "신한은행", "Shinhan Bank"),
            Bank("089", "케이뱅크", "K Bank"),
            Bank("090", "카카오뱅크", "KakaoBank"),
            Bank("092", "토스뱅크", "Toss Bank"),
        )
    }
}
