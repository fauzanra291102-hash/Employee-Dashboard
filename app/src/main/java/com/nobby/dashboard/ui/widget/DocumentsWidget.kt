package com.nobby.dashboard.ui.widget

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.EmployeeDocument
import com.nobby.dashboard.ui.preview.DocumentPreviewActivity
import com.nobby.dashboard.ui.screen.DocItem
import com.nobby.dashboard.ui.screen.SectionHeader
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard

@Composable
fun DocumentsWidget(
    documentData: EmployeeDocument?,
    isLoadingDocs: Boolean,
    docError: String?,
    buildDocumentUrl: (String?) -> String?
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SectionHeader("Dokumen Karyawan")

            when {

                // ⏳ Loading
                isLoadingDocs -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                )
                                ShimmerBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                )
                            }
                        }
                    }
                }

                // ❌ Error
                docError != null -> {
                    Text(
                        docError,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // ✅ Data
                else -> {

                    val documents = listOf(
                        DocItem("KTP", documentData?.ktp),
                        DocItem("KK", documentData?.kk),
                        DocItem("Ijazah", documentData?.ijazahTerakhir),
                        DocItem("Buku Nikah", documentData?.bukuNikah),
                        DocItem("Paspor", documentData?.paspor),
                        DocItem("NPWP", documentData?.npwp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {

                        items(documents) { doc ->

                            val fullUrl = buildDocumentUrl(doc.value)

                            EmployeeDocumentCardGrid(
                                title = doc.title,
                                value = doc.value
                            ) {

                                if (!fullUrl.isNullOrBlank()) {
                                    val intent = Intent(
                                        context,
                                        DocumentPreviewActivity::class.java
                                    )

                                    intent.putExtra("url", fullUrl)
                                    intent.putExtra("title", doc.title)

                                    context.startActivity(intent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun EmployeeDocumentCardGrid(
    title: String,
    value: String?,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        onClick = { if (!value.isNullOrBlank()) onClick() },
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold
                )

                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = if (value.isNullOrBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        primary
                )
            }

            Text(
                if (value.isNullOrBlank()) "Belum tersedia"
                else "Tap untuk lihat dokumen",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

