package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentnear.ui.discovery.components.BorderColor
import com.example.rentnear.ui.discovery.components.PrimaryTeal
import com.example.rentnear.ui.discovery.utils.formatMoney

@Composable
fun RentalExpenseSection(
    monthlyRent: Double,
    serviceCharge: Double,
    utilities: Double,
    parkingFee: Double,
    securityDeposit: Double
) {

    val totalMonthlyExpense =
        monthlyRent + serviceCharge + utilities + parkingFee
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Outlined.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = "Rental Expense Breakdown",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "Monthly",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        ExpenseRow(
            label = "Monthly Rent",
            amount = monthlyRent
        )

        ExpenseRow(
            label = "Service Charge / Maintenance",
            amount = serviceCharge
        )

        ExpenseRow(
            label = "Estimated Utilities (Gas, Water, Electricity)",
            amount = utilities
        )

        if (parkingFee > 0) {

            ExpenseRow(
                label = "Parking Fee",
                amount = parkingFee
            )
        }

        // Total monthly expense
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Total Estimated Monthly",
                    fontWeight = FontWeight.Bold,

                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )

                Text(
                    text = "Includes monthly running expenses",
                    fontSize = 10.sp,
                    color = PrimaryTeal.copy(alpha = 0.75f)
                )
            }

            Text(
                text = formatMoney(totalMonthlyExpense),
                fontSize = 22.sp,
                color = PrimaryTeal,
                fontWeight = FontWeight.Bold
            )
        }

        if (securityDeposit > 0) {
            HorizontalDivider(color = BorderColor)
            ExpenseRow(
                label = "Security Deposit (one-time)",
                amount = securityDeposit
            )
        }
    }
}