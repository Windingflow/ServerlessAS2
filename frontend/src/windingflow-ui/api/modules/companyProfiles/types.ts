export interface CreateCmd {
  website: string
  logo: ObjectFilePathDto
  email: string
  city: string
  country: string
  name: string
  phone: string
  state: string
  street1: string
  street2: string
  zip: string
}
interface ObjectFilePathDto {
  path: string
}
