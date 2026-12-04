package com.example.temuin.feature.claim.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.temuin.feature.review.ui.components.*

@Composable
fun ClaimFormScreen(
    itemName: String = "",
    itemLocation: String = "",
    defaultWhatsapp: String = "",
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onClearError: () -> Unit = {},
    onSubmit: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit = {}
) {

    // STATE FORM
    var characteristics by rememberSaveable {
        mutableStateOf("")
    }

    var whatsapp by rememberSaveable(defaultWhatsapp) {
        mutableStateOf(defaultWhatsapp)
    }

    var agreement by rememberSaveable {
        mutableStateOf(false)
    }

    // DIALOG ERROR
    errorMessage?.let { message ->

        AlertDialog(
            onDismissRequest = onClearError,

            title = {
                Text("Pengajuan Klaim Gagal")
            },

            text = {
                Text(message)
            },

            confirmButton = {
                TextButton(
                    onClick = onClearError
                ) {
                    Text("OK")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TemuinBackground)
    ) {

        // TOP BAR
        TemuinTopBar(
            title = "Formulir Klaim Kepemilikan",
            onBack = {
                if (!isSubmitting) {
                    onBack()
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            // RINGKASAN BARANG
            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),

                elevation =
                    CardDefaults.cardElevation(1.dp)
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Barang yang diklaim:",
                        fontSize = 12.sp,
                        color = TemuinMuted
                    )

                    Text(
                        text = itemName.ifBlank {
                            "Barang Temuan"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TemuinDark
                    )

                    Text(
                        text = "Lokasi: ${
                            itemLocation.ifBlank { "-" }
                        }",
                        fontSize = 13.sp,
                        color = TemuinMuted
                    )
                }
            }

            // FORM BUKTI KEPEMILIKAN
            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),

                elevation =
                    CardDefaults.cardElevation(1.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Bukti & Keterangan Kepemilikan",

                        fontWeight =
                            FontWeight.SemiBold,

                        color = TemuinDark
                    )

                    Text(
                        text =
                            "Jelaskan ciri khusus barang sebagai bukti bahwa barang tersebut adalah milikmu.",

                        fontSize = 12.sp,

                        color = TemuinMuted
                    )

                    // INPUT BUKTI KEPEMILIKAN
                    OutlinedTextField(
                        value = characteristics,

                        onValueChange = {
                            if (it.length <= 1000) {
                                characteristics = it
                            }
                        },

                        enabled = !isSubmitting,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),

                        placeholder = {
                            Text(
                                "Sebutkan ciri khusus, misalnya warna casing, goresan, isi barang, atau tanda kepemilikan lainnya..."
                            )
                        },

                        shape =
                            RoundedCornerShape(12.dp),

                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    TemuinTeal,

                                unfocusedBorderColor =
                                    TemuinBorder
                            )
                    )

                    Text(
                        text =
                            "${characteristics.length}/1000",

                        modifier =
                            Modifier.align(Alignment.End),

                        fontSize = 11.sp,

                        color = TemuinMuted
                    )

                    // INPUT NOMOR WHATSAPP
                    OutlinedTextField(
                        value = whatsapp,

                        onValueChange = {
                            whatsapp = it
                        },

                        enabled = !isSubmitting,

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {
                            Text("Nomor WhatsApp")
                        },

                        placeholder = {
                            Text(
                                "Nomor WhatsApp yang bisa dihubungi"
                            )
                        },

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Phone
                            ),

                        singleLine = true,

                        shape =
                            RoundedCornerShape(12.dp),

                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    TemuinTeal,

                                unfocusedBorderColor =
                                    TemuinBorder
                            )
                    )

                    Text(
                        text =
                            "Nomor ini digunakan untuk menghubungi kamu apabila klaim disetujui.",

                        fontSize = 11.sp,

                        color = TemuinMuted
                    )

                    // PERSETUJUAN
                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = agreement,

                            onCheckedChange = {
                                agreement = it
                            },

                            enabled = !isSubmitting,

                            colors =
                                CheckboxDefaults.colors(
                                    checkedColor =
                                        TemuinTeal
                                )
                        )

                        Text(
                            text =
                                "Saya menyatakan data yang diberikan adalah benar dan dapat dipertanggungjawabkan.",

                            fontSize = 12.sp,

                            color = TemuinMuted
                        )
                    }

                    // TOMBOL AJUKAN KLAIM
                    Button(
                        onClick = {

                            onSubmit(
                                characteristics.trim(),
                                whatsapp.trim()
                            )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        enabled =
                            agreement &&
                                    characteristics.isNotBlank() &&
                                    whatsapp.isNotBlank() &&
                                    !isSubmitting,

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    TemuinTeal
                            ),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        if (isSubmitting) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(20.dp),

                                color = Color.White,

                                strokeWidth = 2.dp
                            )

                            Spacer(
                                Modifier.width(8.dp)
                            )

                            Text("Mengirim Klaim...")

                        } else {

                            Text(
                                text =
                                    "Ajukan Klaim Sekarang",

                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // INFORMASI PROSES KLAIM
            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp),

                colors = CardDefaults.cardColors(
                    containerColor = TemuinPaleBlue
                )
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = "Informasi Pengajuan Klaim",

                        fontWeight =
                            FontWeight.SemiBold,

                        color = TemuinTeal
                    )

                    Text(
                        text =
                            "Pengajuan akan diperiksa oleh pelapor barang. Kamu dapat memantau status klaim melalui halaman Riwayat Klaim.",

                        fontSize = 12.sp,

                        color = TemuinMuted
                    )
                }
            }

            Spacer(
                Modifier.height(12.dp)
            )
        }
    }
}