export interface UserDTO {
    id: number,
    firstName: string,
    lastName: string,
    username: string,
    email: string,
    weight: number,
    height: number,
    activityLevel: string,
    sex: string,
    birthDate: string,
    goal: string,
    areUserDetailsSet: boolean,
    targetCalories: number,
    rmr: number
}

export type UpdateUserDetailsRequestDTO = Pick<
  UserDTO,
  'sex' | 'activityLevel' | 'birthDate' | 'height' | 'weight' | 'goal'
>;

export interface UpdateUserWeightRequestDTO {
    weight: number
}

export interface UserWeightHistoryDTO {
    userWeights: UserWeightEntry[];
};

export interface UserWeightEntry {
    date: string;
    weight: number;
}