package com.example.yeddit.profilesettings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DepartmentClassScreen(
    initialClassInfo: String = "",
    initialDepartment: String = "",
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onConfirmClick: (classInfo: String, department: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var classInfo by remember { mutableStateOf(initialClassInfo) }
    var department by remember { mutableStateOf(initialDepartment) }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle("Department / Class Info")

        EditRoundedField(classInfo, { classInfo = it }, "Class Info")
        Spacer(Modifier.height(12.dp))
        EditRoundedField(department, { department = it }, "Department")
        EditErrorText(errorMessage)

        Spacer(Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditPrimaryButton(
                text = "CONFIRM",
                onClick = { onConfirmClick(classInfo, department) },
                modifier = Modifier.width(160.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DepartmentClassScreenPreview() {
    MaterialTheme { DepartmentClassScreen() }
}