package eu.kanade.presentation.category.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.input.OutputTransformation
import eu.kanade.core.preference.asToggleableState
import eu.kanade.tachiyomi.util.category.CategoryPassword
import eu.kanade.presentation.category.visualName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Security
import mihon.icons.materialsymbols.rounded.VerifiedUser
import tachiyomi.core.common.preference.CheckboxState
import tachiyomi.domain.category.model.Category
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun CategoryCreateDialog(
    onDismissRequest: () -> Unit,
    onCreate: (String) -> Unit,
    categories: List<String>,
) {
    val nameState = rememberTextFieldState()
    val name = nameState.text.toString()

    val focusRequester = remember { FocusRequester() }
    val nameAlreadyExists = remember(name) { categories.contains(name) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = name.isNotEmpty() && !nameAlreadyExists,
                onClick = {
                    onCreate(name)
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(text = stringResource(MR.strings.action_add_category))
        },
        text = {
            OutlinedTextField(
                modifier = Modifier
                    .focusRequester(focusRequester),
                state = nameState,
                label = {
                    Text(text = stringResource(MR.strings.name))
                },
                supportingText = {
                    val msgRes = if (name.isNotEmpty() && nameAlreadyExists) {
                        MR.strings.error_category_exists
                    } else {
                        MR.strings.information_required_plain
                    }
                    Text(text = stringResource(msgRes))
                },
                isError = name.isNotEmpty() && nameAlreadyExists,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        },
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
fun CategoryRenameDialog(
    onDismissRequest: () -> Unit,
    onRename: (String) -> Unit,
    categories: List<String>,
    category: String,
) {
    val nameState = rememberTextFieldState(category)
    val name = nameState.text.toString()
    val valueHasChanged = name != category

    val focusRequester = remember { FocusRequester() }
    val nameAlreadyExists = remember(name) { categories.contains(name) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = valueHasChanged && name.isNotEmpty() && !nameAlreadyExists,
                onClick = {
                    onRename(name)
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(text = stringResource(MR.strings.action_rename_category))
        },
        text = {
            OutlinedTextField(
                modifier = Modifier.focusRequester(focusRequester),
                state = nameState,
                label = { Text(text = stringResource(MR.strings.name)) },
                supportingText = {
                    val msgRes = if (valueHasChanged && nameAlreadyExists) {
                        MR.strings.error_category_exists
                    } else {
                        MR.strings.information_required_plain
                    }
                    Text(text = stringResource(msgRes))
                },
                isError = valueHasChanged && nameAlreadyExists,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        },
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
fun CategoryDeleteDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    category: String,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                onDelete()
                onDismissRequest()
            }) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(text = stringResource(MR.strings.delete_category))
        },
        text = {
            Text(text = stringResource(MR.strings.delete_category_confirmation, category))
        },
    )
}

@Composable
fun ChangeCategoryDialog(
    initialSelection: List<CheckboxState<Category>>,
    onDismissRequest: () -> Unit,
    onEditCategories: () -> Unit,
    onConfirm: (List<Long>, List<Long>) -> Unit,
    hiddenSelection: List<CheckboxState<Category>> = emptyList(),
) {
    if (initialSelection.isEmpty() && hiddenSelection.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = {
                tachiyomi.presentation.core.components.material.TextButton(
                    onClick = {
                        onDismissRequest()
                        onEditCategories()
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_edit_categories))
                }
            },
            title = {
                Text(text = stringResource(MR.strings.action_move_category))
            },
            text = {
                Text(text = stringResource(MR.strings.information_empty_category_dialog))
            },
        )
        return
    }
    var selection by remember { mutableStateOf(initialSelection) }
    // Hidden categories join the list only after their password, and they drop back out of it when the
    // dialog goes away, so the next time he picks categories the password is asked again
    var hiddenRows by remember { mutableStateOf<List<CheckboxState<Category>>>(emptyList()) }
    var showPasswordPrompt by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun toggle(state: CheckboxState<Category>) {
        fun withToggled(list: List<CheckboxState<Category>>): List<CheckboxState<Category>> {
            val index = list.indexOfFirst { it.value.id == state.value.id }
            return if (index == -1) {
                list
            } else {
                list.toMutableList().also { it[index] = state.next() }
            }
        }
        selection = withToggled(selection)
        hiddenRows = withToggled(hiddenRows)
    }

    val rows = selection + hiddenRows

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Row {
                tachiyomi.presentation.core.components.material.TextButton(onClick = {
                    onDismissRequest()
                    onEditCategories()
                }) {
                    Text(text = stringResource(MR.strings.action_edit))
                }
                Spacer(modifier = Modifier.weight(1f))
                tachiyomi.presentation.core.components.material.TextButton(onClick = onDismissRequest) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
                tachiyomi.presentation.core.components.material.TextButton(
                    onClick = {
                        onDismissRequest()
                        onConfirm(
                            rows
                                .filter { it is CheckboxState.State.Checked || it is CheckboxState.TriState.Include }
                                .map { it.value.id },
                            rows
                                .filter { it is CheckboxState.State.None || it is CheckboxState.TriState.None }
                                .map { it.value.id },
                        )
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_ok))
                }
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(MR.strings.action_move_category),
                    modifier = Modifier.weight(1f),
                )
                // Shown only when there is a hidden category to reach: the shield asks for its password,
                // and once they are unlocked the same icon locks them again
                if (hiddenSelection.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            if (hiddenRows.isEmpty()) {
                                showPasswordPrompt = true
                            } else {
                                hiddenRows = emptyList()
                            }
                        },
                    ) {
                        Icon(
                            imageVector = if (hiddenRows.isEmpty()) {
                                MaterialSymbols.Rounded.Security
                            } else {
                                MaterialSymbols.Rounded.VerifiedUser
                            },
                            contentDescription = stringResource(MR.strings.category_lock_hidden_categories),
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                rows.forEach { checkbox ->
                    val onChange: (CheckboxState<Category>) -> Unit = { toggle(it) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChange(checkbox) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        when (checkbox) {
                            is CheckboxState.TriState -> {
                                TriStateCheckbox(
                                    state = checkbox.asToggleableState(),
                                    onClick = { onChange(checkbox) },
                                )
                            }
                            is CheckboxState.State -> {
                                Checkbox(
                                    checked = checkbox.isChecked,
                                    onCheckedChange = { onChange(checkbox) },
                                )
                            }
                        }

                        Text(
                            text = checkbox.value.visualName,
                            modifier = Modifier.padding(horizontal = MaterialTheme.padding.medium),
                        )
                    }
                }
            }
        },
    )

    if (showPasswordPrompt) {
        CategoryPasswordPromptDialog(
            title = stringResource(MR.strings.action_unlock_category),
            description = stringResource(MR.strings.category_lock_enter_password),
            error = passwordError,
            onDismissRequest = {
                showPasswordPrompt = false
                passwordError = false
            },
            onSubmit = { password ->
                scope.launch {
                    // Same digest check the library unlock uses, so a category password works here too
                    val matches = withContext(Dispatchers.Default) {
                        hiddenSelection.any { CategoryPassword.verify(password, it.value.passwordHash) }
                    }
                    if (matches) {
                        hiddenRows = hiddenSelection
                        passwordError = false
                        showPasswordPrompt = false
                    } else {
                        passwordError = true
                    }
                }
            },
        )
    }
}

@Composable
fun CategoryPasswordDialog(
    categoryName: String,
    hasPassword: Boolean,
    onDismissRequest: () -> Unit,
    onSetPassword: (String) -> Unit,
    onRemovePassword: () -> Unit,
) {
    val passwordState = rememberTextFieldState()
    val confirmState = rememberTextFieldState()
    val password = passwordState.text.toString()
    val confirm = confirmState.text.toString()

    // Masks the typed password; the state keeps the real text
    val passwordMask = remember {
        OutputTransformation {
            if (length > 0) replace(0, length, "\u2022".repeat(length))
        }
    }

    val tooShort = password.isNotEmpty() && password.length < CategoryPassword.MIN_LENGTH
    val mismatch = confirm.isNotEmpty() && confirm != password
    val focusRequester = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = password.length >= CategoryPassword.MIN_LENGTH && confirm == password,
                onClick = {
                    onSetPassword(password)
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            Row {
                if (hasPassword) {
                    TextButton(
                        // The caller swaps this dialog for the current-password prompt, so dismissing
                        // here would close the one it just opened
                        onClick = onRemovePassword,
                    ) {
                        Text(text = stringResource(MR.strings.action_remove_category_password))
                    }
                }
                TextButton(onClick = onDismissRequest) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            }
        },
        title = {
            Text(text = stringResource(MR.strings.action_category_lock))
        },
        text = {
            Column {
                Text(text = categoryName, style = MaterialTheme.typography.titleSmall)
                Text(text = stringResource(MR.strings.category_lock_summary))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    state = passwordState,
                    label = { Text(text = stringResource(MR.strings.password)) },
                    supportingText = {
                        if (tooShort) {
                            Text(
                                text = stringResource(
                                    MR.strings.category_lock_password_too_short,
                                    CategoryPassword.MIN_LENGTH,
                                ),
                            )
                        }
                    },
                    isError = tooShort,
                    outputTransformation = passwordMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    state = confirmState,
                    label = { Text(text = stringResource(MR.strings.category_lock_confirm_password)) },
                    supportingText = {
                        if (mismatch) {
                            Text(text = stringResource(MR.strings.category_lock_passwords_differ))
                        }
                    },
                    isError = mismatch,
                    outputTransformation = passwordMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }
        },
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
fun CategoryPasswordPromptDialog(
    title: String,
    description: String,
    error: Boolean,
    onDismissRequest: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    val passwordState = rememberTextFieldState()
    val password = passwordState.text.toString()
    val focusRequester = remember { FocusRequester() }
    val passwordMask = remember {
        OutputTransformation {
            if (length > 0) replace(0, length, "\u2022".repeat(length))
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = password.isNotEmpty(),
                onClick = { onSubmit(password) },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(text = title)
        },
        text = {
            Column {
                Text(text = description)
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    state = passwordState,
                    label = { Text(text = stringResource(MR.strings.password)) },
                    supportingText = {
                        if (error) {
                            Text(text = stringResource(MR.strings.error_wrong_password))
                        }
                    },
                    isError = error,
                    outputTransformation = passwordMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }
        },
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}
