import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BackOfficeLayoutComponent } from './back-office-layout/back-office-layout.component';  // Import the layout component
import { DashboardComponent } from './dashboard/dashboard.component';
import { UserComponent } from './user/user.component';
import { ReclamationComponent } from './reclamation/reclamation.component';
import { Reclamation2Component } from './reclamation2/reclamation2.component';





const routes: Routes = [
  {
    path: '', component: BackOfficeLayoutComponent, children: [
      { path: '', component: DashboardComponent },
      { path: 'User', component: UserComponent },
      { path: 'Reclamation', component: ReclamationComponent },
      { path: 'Reclamation2', component: Reclamation2Component },


    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class BackOfficeRoutingModule { }
