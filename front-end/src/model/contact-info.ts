export class ContactInfo {
  id: number;

  email: string;

  subject: { [key: string]: string };

  message: { [key: string]: string };
}
