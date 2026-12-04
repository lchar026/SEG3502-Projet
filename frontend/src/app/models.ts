export interface Hike {
  id: string;
  title: string;
  description: string;
  trailId: string;
  trailName: string | null;
  organizerId: string;
  startDateTime: string;
  registrationDeadline: string;
  capacity: number;
  confirmedCount: number;
  waitingCount: number;
  status: 'OUVERTE' | 'COMPLETE' | 'FERMEE' | 'ANNULEE' | 'TERMINEE';
  cancellationReason: string | null;
  registrations: Registration[];
}

export interface Registration {
  id: string;
  hikerId: string;
  status: 'CONFIRMEE' | 'EN_ATTENTE' | 'ANNULEE';
  waitlistPosition: number | null;
  signUpDate: string;
}

export interface Trail {
  id: string;
  name: string;
  difficulty: 'FACILE' | 'INTERMEDIAIRE' | 'DIFFICILE';
  lengthKm: number;
  elevationMeters: number;
}

export interface Hiker {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  skillLevel: string;
  membershipStatus: string;
  hasCertification: boolean;
}

export interface Session {
  email: string;
  role: 'ADMIN' | 'ORGANIZER' | 'HIKER';
  hikerId: string | null;
}
