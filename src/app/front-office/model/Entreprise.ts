export class Entreprise {
  id?: number;
  companyDescription?: string;
  address?: string;
  contactNumber?: number;
  reviewCount?: number;
  ratings?: number;
  logo?: string;
  industry?: string;
  companyWebsite?: string;

  constructor(data?: Partial<Entreprise>) {
    Object.assign(this, data);
  }
}
