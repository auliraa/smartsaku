package com.example.smartsaku.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartsaku.R
import kotlinx.coroutines.launch

data class BudgetRulePage(
    val title: String,
    val content: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: androidx.compose.ui.graphics.Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BudgetRuleExplainerModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onGetStarted: () -> Unit
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            val pages = listOf(
                BudgetRulePage(
                    title = "Aturan 50/30/20",
                    content = "Cara mudah mengatur keuangan yang dipopulerkan oleh Senator AS Elizabeth Warren.\n\nMembagi pendapatan setelah pajak menjadi 3 kategori sederhana untuk hidup yang lebih seimbang.",
                    icon = Icons.Default.AccountBalance,
                    color = colorResource(R.color.primary_blue)
                ),
                BudgetRulePage(
                    title = "50% untuk Kebutuhan",
                    content = "Biaya hidup yang wajib dan tidak bisa dihindari seperti:\n\n• Tempat tinggal (sewa/cicilan)\n• Listrik, air, gas\n• Makanan pokok\n• Transportasi\n• Asuransi",
                    icon = Icons.Default.Home,
                    color = colorResource(R.color.primary_tint_60)
                ),
                BudgetRulePage(
                    title = "30% untuk Keinginan",
                    content = "Hal-hal yang membuat hidup lebih menyenangkan:\n\n• Makan di restoran\n• Hiburan & hobi\n• Shopping\n• Liburan\n• Gadget terbaru",
                    icon = Icons.Default.SportsEsports,
                    color = colorResource(R.color.secondary_500)
                ),
                BudgetRulePage(
                    title = "20% untuk Tabungan",
                    content = "Investasi untuk keamanan finansial:\n\n• Tabungan darurat\n• Investasi & reksadana\n• Dana pensiun\n• Pelunasan hutang\n• Rencana masa depan",
                    icon = Icons.Default.Savings,
                    color = colorResource(R.color.accent_600)
                ),
                BudgetRulePage(
                    title = "Siap Memulai?",
                    content = "Masukkan pendapatan bulanan Anda dan SmartSaku akan membantu menerapkan aturan 50/30/20 secara otomatis.\n\nYuk mulai hidup yang lebih teratur!",
                    icon = Icons.Default.TrendingUp,
                    color = colorResource(R.color.primary_blue)
                )
            )

            val pagerState = rememberPagerState(pageCount = { pages.size })
            val scope = rememberCoroutineScope()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.background_50)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = colorResource(R.color.text_secondary)
                            )
                        }
                    }

                    // Content pager
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    ) { pageIndex ->
                        val page = pages[pageIndex]
                        BudgetRulePageContent(
                            page = page,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Page indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pages.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            val animatedWidth by animateFloatAsState(
                                targetValue = if (isSelected) 24f else 8f,
                                label = "indicator_width"
                            )

                            Box(
                                modifier = Modifier
                                    .width(animatedWidth.dp)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected)
                                            colorResource(R.color.primary_blue)
                                        else
                                            colorResource(R.color.text_hint)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Previous button
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = colorResource(R.color.primary_blue)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sebelumnya")
                            }
                        }

                        // Next/Get Started button
                        Button(
                            onClick = {
                                if (pagerState.currentPage < pages.size - 1) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                } else {
                                    onGetStarted()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.primary_blue),
                                contentColor = colorResource(R.color.text_on_primary)
                            )
                        ) {
                            Text(
                                if (pagerState.currentPage < pages.size - 1) "Selanjutnya" else "Mulai Sekarang",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (pagerState.currentPage < pages.size - 1)
                                    Icons.Default.ArrowForward
                                else
                                    Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetRulePageContent(
    page: BudgetRulePage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon with colored background
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(page.color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = page.icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = page.color
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title
        Text(
            text = page.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = colorResource(R.color.text_primary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Content
        Text(
            text = page.content,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 24.sp
            ),
            color = colorResource(R.color.text_secondary),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}