package com.example.salostop.notification

import android.Manifest
import android.os.StrictMode
import com.google.auth.oauth2.GoogleCredentials
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

object AccessToken {
    private const val firebaseMessagingScope="https://www.googleapis.com/auth/firebase.messaging"
    fun getAccessToken() :  String?{
        try {
            val jsonString = "{\n" +
                    "  \"type\": \"service_account\",\n" +
                    "  \"project_id\": \"monetizemynotes\",\n" +
                    "  \"private_key_id\": \"d65bbab1152571aee661bdcf290402949322f017\",\n" +
                    "  \"private_key\": \"-----BEGIN PRIVATE KEY-----\\nMIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQC8I61FmhB2PQZl\\nTs1B6GQMQ5Bxnff4IhZxsS8Gh0hQpWB3DlpPjmrIsid9WG/Wp2BK4jxxVqZQ4WqT\\ntKb4U7yOwTJIoT8wDekFRT1pp6pMFg4dHhLRXr1g9pQ/RwNBva5feey3J+J7Fdfu\\nzUNrpE04y1LccRhDQConuUSGMLZ8UZer2CLl6M1BydyDp9yvMTneN3yaqj1UyVjN\\nINyxhF5j3bcR/WgZTFsq3lCCoUHsBAXtpQiH+phlWPNjzb7JDI8D3ERgo7d7Mx/T\\na2J8K3Wn9qcXogzS86pOMrtkoQUnb1dQdPKD6/4nmI00c6bTw1VfBHLFUQu/GCHz\\ncVWoIOn7AgMBAAECggEAPPUKRQzf3I91LQnVM0+KavbRLB7Uow7YWsnfxKu8YHTU\\nxn5eAHzSWGhwpwoqYlAkwN6AWvCKPpZqo6TanIb1BwPNuP6VrIo1P8HpXfw3DyPu\\nOrztt+yMS4hZDA+EHJ7KiqDEc6t2lA7Fwde7ynqXkpk+JbJ2/AMkJW6/pwLNfYWa\\n0T0s21dQDzsDXntsU1oEjGLhKTd1UR7NRfJ8BevkIR6Z4GammVcwSoY2z5V+9TjE\\nYsrD/yuq7vcUfso7b1LQr3LeZTIzeTV1OdjzlAbZQyAcy33NUCdmQx6lTloovoXt\\nc+47ub0BkS9f/gJAZCkRnGvx4EHnpBNcs93KD8dqYQKBgQD5VYZkUy7p4nXScTkJ\\npUkEBuwcI3ZjH9rc5I2JQNkQSnIuXgtnfFWbErDdP0CGYEJcvDxVKEaRKeq8xPAh\\nIUXikU2TD1EbkMsKCfqI1HMMg5mrzoiw3M/BGG6D4FIaXfEppkCT+JJdDAib8hJD\\nEGn5sxmB815cbtxFiGtkn5owMwKBgQDBK1PEybM3X3vwG/KcwKyInRH4kI+qXG0R\\nlqUY16dZnN8RaEx707OHoICSwZoW04rDEh8ZuzByQkc69lxAM5mhvQurHrpbKD5L\\nFVgYBZWTuYFR2nb6PCdaoL3exYnVlYwE5IkzT7YuPAe3zqN6A4Swy0TgOnoyb6oF\\nRgdv9yv3GQKBgGmyLcR91tdjHttVD/7cyHUikhjjl54xtNALO0zB5sKXLIwnZeI6\\nvPd+FufTloDgcYFqcpEO/8st38qiGcGRn1SKkD4VMibjXI8m58P1e8gESbKhXSTM\\nlm2e88qH34Y56K/lQF758uHq5gNlvQQdAy/NErUZ/BhnDo2TZSNE3VItAoGAJRXS\\nYUdv9sOIIdLbwyhid1/gYV4vlr9j2SqYy6orYNLzKH5joKpGH1W7GXG9yYAXddf2\\nzJPZezYqQrGliFXfuuN2aAXgNTwGqZeRcBsyWkgVAcf1a5k83PNbQHegPLcXSKEv\\njgBRs5Km0K0FSZl/UgnUUVAowaIafCSzrNVBRZECgYByUDV1L7HC008ai4hNui76\\n71Ja/2c/0Rtz1gZnSiV+YBE5Esergp/TktQJ9CwTYFHhtvbRxwd1sIcIHsXP4gUZ\\n6ao3mb88U/DWu8t//uZ+MA+7MQQf5HsF5jwMhko6Ud6++dPKjPkWrHfgcXRCateC\\nwkWGe73RPzIeCM6Rv8cgNA==\\n-----END PRIVATE KEY-----\\n\",\n" +
                    "  \"client_email\": \"firebase-adminsdk-jyppp@monetizemynotes.iam.gserviceaccount.com\",\n" +
                    "  \"client_id\": \"103530634743001871402\",\n" +
                    "  \"auth_uri\": \"https://accounts.google.com/o/oauth2/auth\",\n" +
                    "  \"token_uri\": \"https://oauth2.googleapis.com/token\",\n" +
                    "  \"auth_provider_x509_cert_url\": \"https://www.googleapis.com/oauth2/v1/certs\",\n" +
                    "  \"client_x509_cert_url\": \"https://www.googleapis.com/robot/v1/metadata/x509/firebase-adminsdk-jyppp%40monetizemynotes.iam.gserviceaccount.com\",\n" +
                    "  \"universe_domain\": \"googleapis.com\"\n" +
                    "}"

            val stream = ByteArrayInputStream(jsonString.toByteArray(StandardCharsets.UTF_8))
            val googlecred = GoogleCredentials.fromStream(stream)
                .createScoped(arrayListOf(firebaseMessagingScope))
            googlecred.refresh()
//            println("GUGLLE"+googlecred.accessToken.tokenValue)
            return googlecred.accessToken.tokenValue
        }catch (e: IOException){
            return null
        }
    }
}