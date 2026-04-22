import os
from flask import Flask, request, jsonify
from flask_jwt_extended import JWTManager, create_access_token, jwt_required, get_jwt_identity
from flask_cors import CORS
from dotenv import load_dotenv
from models.models import db, User, UserProfile, MealLog
from datetime import datetime

load_dotenv()

app = Flask(__name__)
CORS(app)

# Configuration
# For local MySQL, replace with your credentials: mysql+pymysql://user:password@localhost/dbname
app.config['SQLALCHEMY_DATABASE_URI'] = os.getenv('DATABASE_URL', 'mysql+pymysql://root:password@localhost/nutrivision_db')
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
app.config['JWT_SECRET_KEY'] = os.getenv('JWT_SECRET_KEY', 'super-secret-key')

db.init_app(app)
jwt = JWTManager(app)

# Create tables if they don't exist
with app.app_context():
    try:
        db.create_all()
    except Exception as e:
        print(f"Error creating database tables: {e}")

# Routes

@app.route('/api/auth/register', methods=['POST'])
def register():
    data = request.get_json()
    if User.query.filter_by(username=data['username']).first():
        return jsonify({"msg": "Username already exists"}), 400

    new_user = User(username=data['username'], email=data['email'])
    new_user.set_password(data['password'])

    db.session.add(new_user)
    db.session.commit()

    # Create empty profile
    profile = UserProfile(user_id=new_user.id)
    db.session.add(profile)
    db.session.commit()

    return jsonify({"msg": "User created successfully"}), 201

@app.route('/api/auth/login', methods=['POST'])
def login():
    data = request.get_json()
    user = User.query.filter_by(username=data['username']).first()

    if user and user.check_password(data['password']):
        access_token = create_access_token(identity=str(user.id))
        return jsonify(access_token=access_token), 200

    return jsonify({"msg": "Bad username or password"}), 401

@app.route('/api/profile', methods=['GET', 'PUT'])
@jwt_required()
def profile():
    user_id = get_jwt_identity()
    profile = UserProfile.query.filter_by(user_id=user_id).first()

    if request.method == 'GET':
        return jsonify({
            "name": profile.name,
            "age": profile.age,
            "weight": profile.weight,
            "height": profile.height,
            "activity_level": profile.activity_level,
            "goal": profile.goal
        })

    data = request.get_json()
    profile.name = data.get('name', profile.name)
    profile.age = data.get('age', profile.age)
    profile.weight = data.get('weight', profile.weight)
    profile.height = data.get('height', profile.height)
    profile.activity_level = data.get('activity_level', profile.activity_level)
    profile.goal = data.get('goal', profile.goal)

    db.session.commit()
    return jsonify({"msg": "Profile updated"}), 200

@app.route('/api/meals', methods=['GET', 'POST'])
@jwt_required()
def meals():
    user_id = get_jwt_identity()

    if request.method == 'GET':
        meals = MealLog.query.filter_by(user_id=user_id).order_by(MealLog.timestamp.desc()).all()
        return jsonify([{
            "id": m.id,
            "food_name": m.food_name,
            "calories": m.calories,
            "protein": m.protein,
            "carbs": m.carbs,
            "fat": m.fat,
            "timestamp": m.timestamp.isoformat()
        } for m in meals])

    data = request.get_json()
    new_meal = MealLog(
        user_id=user_id,
        food_name=data['food_name'],
        calories=data['calories'],
        protein=data.get('protein', 0),
        carbs=data.get('carbs', 0),
        fat=data.get('fat', 0)
    )
    db.session.add(new_meal)
    db.session.commit()
    return jsonify({"msg": "Meal logged", "id": new_meal.id}), 201

@app.route('/api/meals/<int:meal_id>', methods=['DELETE'])
@jwt_required()
def delete_meal(meal_id):
    user_id = get_jwt_identity()
    meal = MealLog.query.filter_by(id=meal_id, user_id=user_id).first()

    if not meal:
        return jsonify({"msg": "Meal not found"}), 404

    db.session.delete(meal)
    db.session.commit()
    return jsonify({"msg": "Meal deleted"}), 200

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
