import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { FooterComponent } from './front-office/footer/footer.component';
import { MatRadioModule } from '@angular/material/radio';

import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { MatSelectModule } from '@angular/material/select';

import { Ng2SearchPipeModule } from 'ng2-search-filter';

import { SafePipe } from './safe.pipe';
import { MatPaginatorModule } from '@angular/material/paginator';
import { NgxPaginationModule } from 'ngx-pagination';

import { MatDatepickerModule } from '@angular/material/datepicker';


import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';

import { MatToolbarModule } from '@angular/material/toolbar';
import { Ng2GoogleChartsModule } from 'ng2-google-charts';

import { Ng2OrderModule } from 'ng2-order-pipe';
import { NgChartsModule } from 'ng2-charts';
import { MatCardModule } from '@angular/material/card';

import { authInterceptorProviders } from './front-office/_helpers/auth.interceptor';






@NgModule({
  declarations: [

    AppComponent,
   
    FooterComponent,
 
    SafePipe,
   
 

  
  ],
  imports: [
    FormsModule  ,
    MatFormFieldModule,
    BrowserModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    FormsModule,
    HttpClientModule,
    MatSelectModule,
    Ng2SearchPipeModule,
    MatPaginatorModule,
    MatDatepickerModule,
    ReactiveFormsModule,
    MatRadioModule,
    MatToolbarModule,
    Ng2GoogleChartsModule,
    NgxPaginationModule,
    MatCardModule,

    NgChartsModule
  ],
  providers: [authInterceptorProviders],
  bootstrap: [AppComponent],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class AppModule { }
