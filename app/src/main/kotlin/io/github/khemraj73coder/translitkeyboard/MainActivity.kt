// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.khemraj73coder.translitkeyboard.core.Transliterator
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{
  MaterialTheme {var sample by remember{mutableStateOf("ma ghar jaanchu")}
   Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
    Text("नेपाली ट्रान्सलिट कीबोर्ड",style=MaterialTheme.typography.headlineSmall)
    Text("तीन चरणमा सुरु गर्नुहोस्")
    Button(onClick={startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))},modifier=Modifier.fillMaxWidth()){Text("१. किबोर्ड सक्षम गर्नुहोस्")}
    Button(onClick={startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))},modifier=Modifier.fillMaxWidth()){Text("२. किबोर्ड चयन गर्नुहोस्")}
    OutlinedTextField(sample,{sample=it},modifier=Modifier.fillMaxWidth(),label={Text("Roman Nepali")})
    Text(Transliterator.translit(sample),style=MaterialTheme.typography.headlineMedium)
    Text("गोपनीयता: इन्टरनेट अनुमति छैन। पाठ फोनमै प्रशोधन हुन्छ।")
    Text("ma → म · ghar → घर · timi → तिमी · jaanchu → जान्छु")
    Text("KRB · Khemraj Bhattarai · Khemraj73@gmail.com · MIT")
   }
  }
 }}
}
