import { NgModule,CUSTOM_ELEMENTS_SCHEMA  } from '@angular/core';
import { CommonModule } from '@angular/common';

import { BackOfficeRoutingModule } from './back-office-routing.module';
import { BackOfficeComponent } from './back-office.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import {ReactiveFormsModule} from "@angular/forms";
import { NgxPaginationModule } from 'ngx-pagination';

import { BackOfficeLayoutComponent } from './back-office-layout/back-office-layout.component';
import { UserComponent } from './user/user.component';
import { FormsModule } from '@angular/forms';
import { NgChartsModule } from 'ng2-charts';
import { ReclamationComponent } from './reclamation/reclamation.component';
import { Reclamation2Component } from './reclamation2/reclamation2.component';






@NgModule({
  declarations: [
    BackOfficeComponent,
    DashboardComponent,
  
    BackOfficeLayoutComponent,
       UserComponent,
       Reclamation2Component,
       ReclamationComponent,
  ],
    imports: [
      NgChartsModule,  // Correct import for ng2-charts

      NgxPaginationModule,
        CommonModule,
        FormsModule, 
        BackOfficeRoutingModule,
        ReactiveFormsModule
    ],  schemas: [CUSTOM_ELEMENTS_SCHEMA] // Add this line


})
export class BackOfficeModule { }
