import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { BackOfficeRoutingModule } from './back-office-routing.module';
import { BackOfficeComponent } from './back-office.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import {ReactiveFormsModule} from "@angular/forms";

import { BackOfficeLayoutComponent } from './back-office-layout/back-office-layout.component';
import { UserComponent } from './user/user.component';
import { FormsModule } from '@angular/forms';



@NgModule({
  declarations: [
    BackOfficeComponent,
    DashboardComponent,
  
    BackOfficeLayoutComponent,
       UserComponent
  ],
    imports: [
        CommonModule,
        FormsModule, 
        BackOfficeRoutingModule,
        ReactiveFormsModule
    ]
})
export class BackOfficeModule { }
