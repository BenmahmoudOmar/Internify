import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { FrontOfficeComponent } from './front-office.component';
import {NavbarComponent} from "./navbar/navbar.component";
import { RegisterComponent } from './register/register.component';



import { LoginComponent } from './login/login.component';
import { ProfileComponent } from './profile/profile.component';
import { EmailVerificationComponent } from './email-verification/email-verification.component';
import { PasswordForgetComponent } from './password-forget/password-forget.component';  
import { TwoFactorComponent } from './two-factor/two-factor.component';
import { ReclamationComponent } from './reclamation/reclamation.component';


const routes: Routes = [
  { path: '', component: NavbarComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'Reclamation', component: ReclamationComponent },

  

  {
    path: 'login',
    component: LoginComponent
  },

  {
    path: 'TwoFactor/:username/:message',
    component: TwoFactorComponent
  },
  

   {
    path: 'profile',
    component: ProfileComponent
  } ,
  { path: 'verify', component: EmailVerificationComponent },
  { path: 'passwordforget/:username', component: PasswordForgetComponent },
];
@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class FrontOfficeRoutingModule { }
