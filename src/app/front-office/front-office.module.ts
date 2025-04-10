import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { FrontOfficeRoutingModule } from './front-office-routing.module';
import { FrontOfficeComponent } from './front-office.component';
import { NavbarComponent } from './navbar/navbar.component';


import { BrowserModule } from '@angular/platform-browser';


import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';


import { LoginComponent } from './login/login.component';
import { ProfileComponent } from './profile/profile.component';
import { authInterceptorProviders } from './_helpers/auth.interceptor';
import { EmailVerificationComponent } from './email-verification/email-verification.component';
import { PasswordForgetComponent } from './password-forget/password-forget.component';
import { TwoFactorComponent } from './two-factor/two-factor.component';  


import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';



import { RegisterComponent } from './register/register.component';
import { UnauthorizedComponent } from './_services/pages/unauthorized/unauthorized.component';
import { ReclamationComponent } from './reclamation/reclamation.component';





@NgModule({
  declarations: [
    LoginComponent,
    EmailVerificationComponent,
    PasswordForgetComponent,
    TwoFactorComponent,
    ProfileComponent,
    FrontOfficeComponent,
    RegisterComponent,
    NavbarComponent,
    UnauthorizedComponent,
    ReclamationComponent
  ],
  imports: [
    CommonModule,
    FormsModule, ReactiveFormsModule ,
    FrontOfficeRoutingModule
  ],

})
export class FrontOfficeModule { }
